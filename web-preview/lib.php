<?php
declare(strict_types=1);

const APP_SESSION_COOKIE = 'kenechukwu_session';
const APP_SESSION_TTL = 60 * 60 * 24 * 14;
const APP_MAX_ATTACHMENT_BYTES = 12 * 1024 * 1024;

function db(): PDO
{
    static $pdo;
    if ($pdo instanceof PDO) {
        return $pdo;
    }

    $path = getenv('APP_DB_PATH') ?: __DIR__ . '/data/kenechukwu.sqlite';
    $directory = dirname($path);
    if (!is_dir($directory)) {
        mkdir($directory, 0770, true);
    }

    $pdo = new PDO('sqlite:' . $path, null, null, [
        PDO::ATTR_ERRMODE => PDO::ERRMODE_EXCEPTION,
        PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC,
        PDO::ATTR_EMULATE_PREPARES => false,
    ]);
    $pdo->exec('PRAGMA foreign_keys = ON');
    $pdo->exec('PRAGMA journal_mode = WAL');
    migrate($pdo);
    return $pdo;
}

function migrate(PDO $pdo): void
{
    $pdo->exec(<<<'SQL'
CREATE TABLE IF NOT EXISTS users (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    username TEXT NOT NULL UNIQUE,
    display_name TEXT NOT NULL,
    password_hash TEXT NOT NULL,
    google_email TEXT UNIQUE,
    role TEXT NOT NULL DEFAULT 'member',
    disabled INTEGER NOT NULL DEFAULT 0,
    created_at INTEGER NOT NULL
);
CREATE TABLE IF NOT EXISTS sessions (
    token_hash TEXT PRIMARY KEY,
    user_id INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    csrf_token TEXT NOT NULL,
    created_at INTEGER NOT NULL,
    expires_at INTEGER NOT NULL,
    last_seen_at INTEGER NOT NULL
);
CREATE INDEX IF NOT EXISTS sessions_expiry_idx ON sessions(expires_at);
CREATE TABLE IF NOT EXISTS login_attempts (
    attempt_key TEXT PRIMARY KEY,
    failures INTEGER NOT NULL DEFAULT 0,
    window_started_at INTEGER NOT NULL,
    locked_until INTEGER NOT NULL DEFAULT 0
);
CREATE TABLE IF NOT EXISTS messages (
    id TEXT PRIMARY KEY,
    sender_id INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    recipient_id INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    body TEXT NOT NULL DEFAULT '',
    attachment BLOB,
    attachment_name TEXT,
    attachment_mime TEXT,
    attachment_size INTEGER NOT NULL DEFAULT 0,
    kind TEXT NOT NULL DEFAULT 'text',
    created_at INTEGER NOT NULL
);
CREATE INDEX IF NOT EXISTS messages_pair_idx ON messages(sender_id, recipient_id, created_at);
SQL);

    $now = time();
    $seedUsers = [
        [
            'romeo',
            'Romeo',
            'pbkdf2_sha256$210000$k7KG4CiqruHxAq9tED0FqA$N-jHf4Mfl1JN1WKAShqCcb8EHTs7tc5N4qdKnHgAEsw',
            'ugwukingsley797@gmail.com',
        ],
        [
            'juliet',
            'Juliet',
            'pbkdf2_sha256$210000$Zo-ImtXHMFbA872-6aE7Ig$6S8CxeNgsl17PLHNvz3Addr0p7gDayCZ0mWDB60movY',
            null,
        ],
    ];
    $statement = $pdo->prepare(<<<'SQL'
INSERT INTO users (username, display_name, password_hash, google_email, role, created_at)
VALUES (:username, :display_name, :password_hash, :google_email, 'member', :created_at)
ON CONFLICT(username) DO UPDATE SET
    display_name = excluded.display_name,
    google_email = COALESCE(users.google_email, excluded.google_email)
SQL);
    foreach ($seedUsers as [$username, $displayName, $passwordHash, $googleEmail]) {
        $statement->execute([
            ':username' => $username,
            ':display_name' => $displayName,
            ':password_hash' => $passwordHash,
            ':google_email' => $googleEmail,
            ':created_at' => $now,
        ]);
    }
    $pdo->prepare('DELETE FROM sessions WHERE expires_at < ?')->execute([$now]);
}

function json_response(array $payload, int $status = 200): never
{
    http_response_code($status);
    header('Content-Type: application/json; charset=utf-8');
    echo json_encode($payload, JSON_UNESCAPED_SLASHES | JSON_UNESCAPED_UNICODE);
    exit;
}

function request_json(): array
{
    $raw = file_get_contents('php://input') ?: '';
    $decoded = json_decode($raw, true);
    return is_array($decoded) ? $decoded : $_POST;
}

function base64url_decode(string $value): string|false
{
    $value = strtr($value, '-_', '+/');
    $padding = strlen($value) % 4;
    if ($padding > 0) {
        $value .= str_repeat('=', 4 - $padding);
    }
    return base64_decode($value, true);
}

function password_matches(string $password, string $encoded): bool
{
    $parts = explode('$', $encoded);
    if (count($parts) !== 4 || $parts[0] !== 'pbkdf2_sha256') {
        return false;
    }
    $iterations = (int) $parts[1];
    $salt = base64url_decode($parts[2]);
    $expected = base64url_decode($parts[3]);
    if ($iterations < 100000 || $salt === false || $expected === false) {
        return false;
    }
    $actual = hash_pbkdf2('sha256', $password, $salt, $iterations, strlen($expected), true);
    return hash_equals($expected, $actual);
}

function secure_connection(): bool
{
    return (!empty($_SERVER['HTTPS']) && $_SERVER['HTTPS'] !== 'off') || ($_SERVER['HTTP_X_FORWARDED_PROTO'] ?? '') === 'https';
}

function client_ip(): string
{
    return substr((string) ($_SERVER['REMOTE_ADDR'] ?? 'unknown'), 0, 80);
}

function set_auth_cookie(string $rawToken): void
{
    setcookie(APP_SESSION_COOKIE, $rawToken, [
        'expires' => time() + APP_SESSION_TTL,
        'path' => '/',
        'secure' => secure_connection(),
        'httponly' => true,
        'samesite' => 'Lax',
    ]);
}

function clear_auth_cookie(): void
{
    setcookie(APP_SESSION_COOKIE, '', [
        'expires' => time() - 3600,
        'path' => '/',
        'secure' => secure_connection(),
        'httponly' => true,
        'samesite' => 'Lax',
    ]);
}

function create_session(int $userId): array
{
    $pdo = db();
    $rawToken = bin2hex(random_bytes(32));
    $tokenHash = hash('sha256', $rawToken);
    $csrfToken = bin2hex(random_bytes(24));
    $now = time();
    $pdo->prepare('INSERT INTO sessions (token_hash, user_id, csrf_token, created_at, expires_at, last_seen_at) VALUES (?, ?, ?, ?, ?, ?)')
        ->execute([$tokenHash, $userId, $csrfToken, $now, $now + APP_SESSION_TTL, $now]);
    set_auth_cookie($rawToken);
    return ['csrfToken' => $csrfToken, 'expiresAt' => $now + APP_SESSION_TTL];
}

function current_session(): ?array
{
    static $session;
    static $loaded = false;
    if ($loaded) {
        return $session;
    }
    $loaded = true;
    $rawToken = $_COOKIE[APP_SESSION_COOKIE] ?? '';
    if (!is_string($rawToken) || !preg_match('/^[a-f0-9]{64}$/', $rawToken)) {
        return null;
    }
    $statement = db()->prepare('SELECT s.*, u.username, u.display_name, u.google_email, u.role FROM sessions s JOIN users u ON u.id = s.user_id WHERE s.token_hash = ? AND s.expires_at > ? AND u.disabled = 0');
    $statement->execute([hash('sha256', $rawToken), time()]);
    $session = $statement->fetch() ?: null;
    if ($session) {
        db()->prepare('UPDATE sessions SET last_seen_at = ? WHERE token_hash = ?')->execute([time(), $session['token_hash']]);
    }
    return $session;
}

function current_user(): ?array
{
    $session = current_session();
    if (!$session) {
        return null;
    }
    return [
        'id' => (int) $session['user_id'],
        'username' => $session['username'],
        'displayName' => $session['display_name'],
        'googleEmail' => $session['google_email'],
        'role' => $session['role'],
    ];
}

function require_user(): array
{
    $user = current_user();
    if (!$user) {
        json_response(['error' => 'Authentication required.'], 401);
    }
    return $user;
}

function require_csrf(): void
{
    $session = current_session();
    $provided = (string) ($_SERVER['HTTP_X_CSRF_TOKEN'] ?? $_POST['csrfToken'] ?? '');
    if (!$session || $provided === '' || !hash_equals((string) $session['csrf_token'], $provided)) {
        json_response(['error' => 'Invalid CSRF token.'], 419);
    }
}

function login_user(string $username, string $password): array
{
    $username = strtolower(trim($username));
    $key = hash('sha256', client_ip() . '|' . $username);
    $pdo = db();
    $now = time();
    $attempt = $pdo->prepare('SELECT * FROM login_attempts WHERE attempt_key = ?');
    $attempt->execute([$key]);
    $attemptRow = $attempt->fetch();
    if ($attemptRow && (int) $attemptRow['locked_until'] > $now) {
        throw new RuntimeException('Too many attempts. Try again in a minute.');
    }

    $statement = $pdo->prepare('SELECT * FROM users WHERE username = ? AND disabled = 0');
    $statement->execute([$username]);
    $user = $statement->fetch();
    if (!$user || !password_matches($password, (string) $user['password_hash'])) {
        $failures = $attemptRow ? (int) $attemptRow['failures'] + 1 : 1;
        $lockedUntil = $failures >= 5 ? $now + 60 : 0;
        $pdo->prepare('INSERT INTO login_attempts (attempt_key, failures, window_started_at, locked_until) VALUES (?, ?, ?, ?) ON CONFLICT(attempt_key) DO UPDATE SET failures = excluded.failures, locked_until = excluded.locked_until')
            ->execute([$key, $failures, $attemptRow ? (int) $attemptRow['window_started_at'] : $now, $lockedUntil]);
        throw new RuntimeException('Invalid username or password.');
    }
    $pdo->prepare('DELETE FROM login_attempts WHERE attempt_key = ?')->execute([$key]);
    $session = create_session((int) $user['id']);
    return ['user' => $user, 'session' => $session];
}

function logout_user(): void
{
    $rawToken = $_COOKIE[APP_SESSION_COOKIE] ?? '';
    if (is_string($rawToken) && preg_match('/^[a-f0-9]{64}$/', $rawToken)) {
        db()->prepare('DELETE FROM sessions WHERE token_hash = ?')->execute([hash('sha256', $rawToken)]);
    }
    clear_auth_cookie();
}

function verify_firebase_google_token(string $idToken): ?string
{
    if ($idToken === '' || strlen($idToken) > 12000) {
        return null;
    }
    $apiKey = getenv('FIREBASE_WEB_API_KEY') ?: 'AIzaSyCS460AWiT-vG9E9-idJ35ybgggmJXsvUA';
    $endpoint = 'https://identitytoolkit.googleapis.com/v1/accounts:lookup?key=' . rawurlencode($apiKey);
    $context = stream_context_create([
        'http' => [
            'method' => 'POST',
            'header' => "Content-Type: application/json\r\n",
            'content' => json_encode(['idToken' => $idToken]),
            'timeout' => 8,
            'ignore_errors' => true,
        ],
    ]);
    $response = @file_get_contents($endpoint, false, $context);
    if ($response === false) {
        return null;
    }
    $decoded = json_decode($response, true);
    $identity = $decoded['users'][0] ?? null;
    if (!is_array($identity) || ($identity['emailVerified'] ?? false) !== true) {
        return null;
    }
    $email = strtolower((string) ($identity['email'] ?? ''));
    if ($email !== 'ugwukingsley797@gmail.com') {
        return null;
    }
    return $email;
}

function login_google_user(string $idToken): array
{
    $email = verify_firebase_google_token($idToken);
    if (!$email) {
        throw new RuntimeException('That Google account is not authorized for this dashboard.');
    }
    $statement = db()->prepare('SELECT * FROM users WHERE lower(google_email) = ? AND disabled = 0');
    $statement->execute([$email]);
    $user = $statement->fetch();
    if (!$user) {
        throw new RuntimeException('The Google account is not mapped to a dashboard user.');
    }
    return ['user' => $user, 'session' => create_session((int) $user['id'])];
}

function public_user(array $user): array
{
    return [
        'id' => (int) $user['id'],
        'username' => $user['username'],
        'displayName' => $user['display_name'] ?? $user['displayName'] ?? $user['username'],
        'role' => $user['role'] ?? 'member',
    ];
}

function find_chat_partner(int $userId): ?array
{
    $statement = db()->prepare('SELECT id, username, display_name, role FROM users WHERE id <> ? AND disabled = 0 ORDER BY id LIMIT 1');
    $statement->execute([$userId]);
    $partner = $statement->fetch();
    return $partner ? public_user($partner) : null;
}

function attachment_kind(string $mime): ?string
{
    if (str_starts_with($mime, 'audio/')) {
        return in_array($mime, ['audio/webm', 'audio/ogg', 'audio/mpeg', 'audio/wav', 'audio/mp4', 'audio/aac'], true) ? 'audio' : null;
    }
    if (str_starts_with($mime, 'image/')) {
        return in_array($mime, ['image/jpeg', 'image/png', 'image/gif', 'image/webp'], true) ? 'image' : null;
    }
    return in_array($mime, ['application/pdf', 'text/plain'], true) ? 'file' : null;
}
