<?php
declare(strict_types=1);

require __DIR__ . '/lib.php';

header('X-Content-Type-Options: nosniff');
header('Referrer-Policy: same-origin');
header('Cache-Control: no-store');

$route = (string) ($_GET['route'] ?? 'me');

try {
    if ($route === 'health') {
        db();
        json_response(['ok' => true, 'service' => 'kenechukwu-mara']);
    }

    if ($route === 'login' && $_SERVER['REQUEST_METHOD'] === 'POST') {
        $input = request_json();
        $username = (string) ($input['username'] ?? '');
        $password = (string) ($input['password'] ?? '');
        if ($username === '' || $password === '') {
            json_response(['error' => 'Username and password are required.'], 422);
        }
        $result = login_user($username, $password);
        json_response(['user' => public_user($result['user']), 'partner' => find_chat_partner((int) $result['user']['id']), 'csrfToken' => $result['session']['csrfToken']]);
    }

    if ($route === 'google-login' && $_SERVER['REQUEST_METHOD'] === 'POST') {
        $input = request_json();
        $result = login_google_user((string) ($input['idToken'] ?? ''));
        json_response(['user' => public_user($result['user']), 'partner' => find_chat_partner((int) $result['user']['id']), 'csrfToken' => $result['session']['csrfToken']]);
    }

    if ($route === 'logout' && $_SERVER['REQUEST_METHOD'] === 'POST') {
        require_user();
        require_csrf();
        logout_user();
        json_response(['ok' => true]);
    }

    if ($route === 'me' && $_SERVER['REQUEST_METHOD'] === 'GET') {
        $user = current_user();
        $session = current_session();
        $partner = $user ? find_chat_partner($user['id']) : null;
        json_response([
            'user' => $user,
            'partner' => $partner,
            'csrfToken' => $session['csrf_token'] ?? null,
        ]);
    }

    if ($route === 'messages' && $_SERVER['REQUEST_METHOD'] === 'GET') {
        $user = require_user();
        $with = (int) ($_GET['with'] ?? 0);
        if ($with <= 0 || $with === $user['id']) {
            json_response(['error' => 'Choose a valid chat partner.'], 422);
        }
        $statement = db()->prepare(<<<'SQL'
SELECT m.id, m.sender_id, m.recipient_id, m.body, m.attachment_name,
       m.attachment_mime, m.attachment_size, m.kind, m.created_at,
       u.username AS sender_username, u.display_name AS sender_name
FROM messages m
JOIN users u ON u.id = m.sender_id
WHERE (m.sender_id = :me AND m.recipient_id = :with)
   OR (m.sender_id = :with AND m.recipient_id = :me)
ORDER BY m.created_at ASC
LIMIT 250
SQL);
        $statement->execute([':me' => $user['id'], ':with' => $with]);
        $messages = [];
        foreach ($statement as $message) {
            $messages[] = [
                'id' => $message['id'],
                'senderId' => (int) $message['sender_id'],
                'senderUsername' => $message['sender_username'],
                'senderName' => $message['sender_name'],
                'body' => $message['body'],
                'kind' => $message['kind'],
                'attachmentName' => $message['attachment_name'],
                'attachmentMime' => $message['attachment_mime'],
                'attachmentSize' => (int) $message['attachment_size'],
                'attachmentUrl' => $message['attachment_name'] ? 'api.php?route=attachment&id=' . rawurlencode($message['id']) : null,
                'createdAt' => (int) $message['created_at'],
            ];
        }
        json_response(['messages' => $messages]);
    }

    if ($route === 'send-message' && $_SERVER['REQUEST_METHOD'] === 'POST') {
        $user = require_user();
        require_csrf();
        $recipientId = (int) ($_POST['recipientId'] ?? 0);
        $body = trim((string) ($_POST['body'] ?? ''));
        if ($recipientId <= 0 || $recipientId === $user['id']) {
            json_response(['error' => 'Choose a valid recipient.'], 422);
        }
        $recipientCheck = db()->prepare('SELECT id FROM users WHERE id = ? AND disabled = 0');
        $recipientCheck->execute([$recipientId]);
        if (!$recipientCheck->fetchColumn()) {
            json_response(['error' => 'Recipient not found.'], 404);
        }
        $attachment = null;
        $attachmentName = null;
        $attachmentMime = null;
        $attachmentSize = 0;
        $kind = 'text';
        if (isset($_FILES['attachment']) && (int) $_FILES['attachment']['error'] !== UPLOAD_ERR_NO_FILE) {
            $file = $_FILES['attachment'];
            if ((int) $file['error'] !== UPLOAD_ERR_OK || !is_uploaded_file($file['tmp_name'])) {
                json_response(['error' => 'The attachment upload failed.'], 422);
            }
            $attachmentSize = (int) $file['size'];
            if ($attachmentSize <= 0 || $attachmentSize > APP_MAX_ATTACHMENT_BYTES) {
                json_response(['error' => 'Attachments must be smaller than 12 MB.'], 413);
            }
            $attachmentMime = (new finfo(FILEINFO_MIME_TYPE))->file($file['tmp_name']) ?: '';
            $kind = attachment_kind($attachmentMime) ?? '';
            if ($kind === '') {
                json_response(['error' => 'That attachment type is not allowed.'], 415);
            }
            $attachment = file_get_contents($file['tmp_name']);
            $attachmentName = preg_replace('/[^A-Za-z0-9._ -]/', '_', basename((string) $file['name'])) ?: 'attachment';
            $attachmentName = substr($attachmentName, 0, 160);
        }
        if ($body === '' && $attachment === null) {
            json_response(['error' => 'Write a message or attach a file.'], 422);
        }
        if (strlen($body) > 16000) {
            json_response(['error' => 'Messages are limited to 4,000 characters.'], 422);
        }
        $messageId = bin2hex(random_bytes(16));
        db()->prepare('INSERT INTO messages (id, sender_id, recipient_id, body, attachment, attachment_name, attachment_mime, attachment_size, kind, created_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)')
            ->execute([$messageId, $user['id'], $recipientId, $body, $attachment, $attachmentName, $attachmentMime, $attachmentSize, $kind, time()]);
        json_response(['ok' => true, 'id' => $messageId]);
    }

    if ($route === 'attachment' && $_SERVER['REQUEST_METHOD'] === 'GET') {
        $user = require_user();
        $id = (string) ($_GET['id'] ?? '');
        if (!preg_match('/^[a-f0-9]{32}$/', $id)) {
            http_response_code(404);
            exit;
        }
        $statement = db()->prepare('SELECT attachment, attachment_name, attachment_mime, sender_id, recipient_id FROM messages WHERE id = ?');
        $statement->execute([$id]);
        $message = $statement->fetch();
        if (!$message || ($user['id'] !== (int) $message['sender_id'] && $user['id'] !== (int) $message['recipient_id']) || $message['attachment'] === null) {
            http_response_code(404);
            exit;
        }
        header('Content-Type: ' . $message['attachment_mime']);
        header('Content-Length: ' . strlen($message['attachment']));
        header('Content-Disposition: inline; filename="' . addcslashes((string) $message['attachment_name'], "\\\"") . '"');
        echo $message['attachment'];
        exit;
    }

    json_response(['error' => 'Unknown route.'], 404);
} catch (Throwable $error) {
    if ($error instanceof RuntimeException) {
        json_response(['error' => $error->getMessage()], 401);
    }
    error_log($error->getMessage());
    json_response(['error' => 'The server could not complete that request.'], 500);
}
