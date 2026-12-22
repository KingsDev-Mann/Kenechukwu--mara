<?php
declare(strict_types=1);
require __DIR__ . '/lib.php';
db();
$poems = json_decode((string) file_get_contents(__DIR__ . '/poems.json'), true) ?: [];
$poemIndex = $poems === [] ? 0 : (int) (floor(time() / 86400) % count($poems));
$todayPoem = $poems[$poemIndex] ?? ['title' => 'Today’s confession', 'text' => 'Mara, your style turns every ordinary day into a reason to believe in love.'];
$cspNonce = base64_encode(random_bytes(16));
header('X-Content-Type-Options: nosniff');
header('X-Frame-Options: DENY');
header('Referrer-Policy: same-origin');
header("Content-Security-Policy: default-src 'self'; script-src 'self' https://www.gstatic.com 'nonce-{$cspNonce}'; style-src 'self' 'unsafe-inline' https://fonts.googleapis.com; font-src https://fonts.gstatic.com; img-src 'self' data: blob:; media-src 'self' blob:; connect-src 'self' https://identitytoolkit.googleapis.com https://securetoken.googleapis.com https://www.googleapis.com https://accounts.google.com; frame-src https://*.firebaseapp.com https://accounts.google.com");
?>
<!doctype html>
<html lang="en">
<head>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Kenechukwu — Romeo & Juliet</title>
  <link rel="preconnect" href="https://fonts.googleapis.com">
  <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
  <link href="https://fonts.googleapis.com/css2?family=DM+Sans:wght@400;500;600;700&family=Playfair+Display:wght@500;600;700&display=swap" rel="stylesheet">
  <link rel="stylesheet" href="style.css">
  <style>
    :root { --ink:#27211d; --muted:#766b61; --cream:#f8f1ea; --paper:#fffaf6; --rose:#bd6f50; --rose-dark:#8f4f3c; --line:rgba(39,33,29,.12); }
    body { background:var(--cream); color:var(--ink); }
    .app-shell { min-height:100vh; display:grid; grid-template-rows:auto 1fr; }
    .app-header { display:flex; align-items:center; justify-content:space-between; gap:20px; padding:20px clamp(20px,5vw,72px); background:rgba(248,241,234,.9); border-bottom:1px solid var(--line); position:sticky; top:0; z-index:5; backdrop-filter:blur(12px); }
    .app-brand { display:flex; align-items:center; gap:12px; color:inherit; text-decoration:none; }
    .app-brand-mark { display:grid; place-items:center; width:38px; height:38px; border-radius:50%; background:var(--ink); color:#fffaf6; font-family:Georgia,serif; font-size:1.35rem; }
    .app-brand strong, .app-brand small { display:block; }
    .app-brand small { color:var(--muted); margin-top:2px; }
    .app-header-actions { display:flex; align-items:center; gap:14px; }
    .theme-control { position:relative; z-index:20; }
    .theme-picker { position:absolute; width:1px; height:1px; opacity:0; pointer-events:none; }
    .theme-button { display:flex; align-items:center; gap:9px; min-width:148px; border:1px solid var(--line); border-radius:16px; background:rgba(255,250,246,.78); color:var(--ink); padding:8px 10px; cursor:pointer; box-shadow:0 8px 24px rgba(54,38,23,.06); text-align:left; }
    .theme-button:hover, .theme-button[aria-expanded="true"] { border-color:var(--rose); box-shadow:0 10px 28px rgba(120,66,52,.14); }
    .theme-button-icon { display:grid; place-items:center; width:30px; height:30px; border-radius:10px; background:linear-gradient(135deg,#f3b6b1,#a94e52); font-size:1rem; }
    .theme-button-copy { display:grid; gap:1px; flex:1; }
    .theme-button-copy small { color:var(--muted); font-size:.58rem; letter-spacing:.08em; text-transform:uppercase; }
    .theme-button-copy strong { font-size:.76rem; font-weight:700; }
    .theme-button-chevron { color:var(--muted); font-size:.9rem; }
    .theme-panel[hidden] { display:none; }
    .theme-panel { position:absolute; top:calc(100% + 10px); right:0; width:min(330px,calc(100vw - 32px)); padding:16px; border:1px solid rgba(255,255,255,.55); border-radius:20px; background:rgba(255,250,246,.94); color:var(--ink); box-shadow:0 22px 60px rgba(54,38,23,.2); backdrop-filter:blur(18px); }
    .theme-panel-head { display:flex; justify-content:space-between; gap:12px; align-items:flex-start; margin-bottom:12px; }
    .theme-panel-head p { margin:0 0 4px; color:var(--rose); font-size:.58rem; font-weight:800; letter-spacing:.12em; }
    .theme-panel-head strong { font:600 1.05rem/1.1 'Playfair Display',Georgia,serif; }
    .theme-panel-close { border:0; background:transparent; color:var(--muted); font-size:1.3rem; cursor:pointer; }
    .theme-grid { display:grid; gap:8px; }
    .theme-option { display:grid; grid-template-columns:32px 1fr auto; align-items:center; gap:10px; width:100%; padding:10px; border:1px solid var(--line); border-radius:14px; background:rgba(255,255,255,.58); color:var(--ink); cursor:pointer; text-align:left; transition:transform .2s ease,border-color .2s ease,background .2s ease; }
    .theme-option:hover, .theme-option.selected { border-color:var(--rose); background:rgba(255,243,237,.95); transform:translateY(-1px); }
    .theme-option-icon { display:grid; place-items:center; width:30px; height:30px; border-radius:10px; font-size:1rem; }
    .theme-option[data-theme-choice="rose-letter"] .theme-option-icon { background:#f6d2cf; }.theme-option[data-theme-choice="moonlit"] .theme-option-icon { background:#d7c5e4; }.theme-option[data-theme-choice="garden"] .theme-option-icon { background:#d5e8d4; }.theme-option[data-theme-choice="sunset"] .theme-option-icon { background:#ffd3aa; }
    .theme-option-copy { display:grid; gap:2px; }.theme-option-copy strong { font-size:.78rem; }.theme-option-copy small { color:var(--muted); font-size:.66rem; line-height:1.25; }
    .theme-swatches { display:flex; gap:4px; }.theme-swatches i { display:block; width:8px; height:8px; border-radius:50%; }
    .theme-option[data-theme-choice="rose-letter"] .theme-swatches i:nth-child(1) { background:#fff1eb; }.theme-option[data-theme-choice="rose-letter"] .theme-swatches i:nth-child(2) { background:#bd6f50; }.theme-option[data-theme-choice="rose-letter"] .theme-swatches i:nth-child(3) { background:#8f4f3c; }
    .theme-option[data-theme-choice="moonlit"] .theme-swatches i:nth-child(1) { background:#17131d; }.theme-option[data-theme-choice="moonlit"] .theme-swatches i:nth-child(2) { background:#df9aab; }.theme-option[data-theme-choice="moonlit"] .theme-swatches i:nth-child(3) { background:#47304e; }
    .theme-option[data-theme-choice="garden"] .theme-swatches i:nth-child(1) { background:#eef3ec; }.theme-option[data-theme-choice="garden"] .theme-swatches i:nth-child(2) { background:#9a6b58; }.theme-option[data-theme-choice="garden"] .theme-swatches i:nth-child(3) { background:#c6ddc4; }
    .theme-option[data-theme-choice="sunset"] .theme-swatches i:nth-child(1) { background:#fff0e6; }.theme-option[data-theme-choice="sunset"] .theme-swatches i:nth-child(2) { background:#c45c4a; }.theme-option[data-theme-choice="sunset"] .theme-swatches i:nth-child(3) { background:#ffd3aa; }
    .signed-user { color:var(--muted); font-size:.9rem; }
    .app-main { width:min(1180px, calc(100% - 40px)); margin:0 auto; padding:56px 0 80px; }
    .auth-layout { min-height:calc(100vh - 82px); display:grid; grid-template-columns:1.05fr .95fr; gap:48px; align-items:center; }
    .auth-copy h1 { max-width:650px; margin:10px 0 20px; font:600 clamp(3rem,7vw,6.2rem)/.94 'Playfair Display', Georgia, serif; letter-spacing:-.06em; }
    .auth-copy h1 em { color:var(--rose); font-weight:500; }
    .auth-copy .lede { max-width:560px; color:var(--muted); font-size:1.12rem; line-height:1.7; }
    .login-card, .dashboard-card { background:var(--paper); border:1px solid var(--line); border-radius:26px; box-shadow:0 18px 60px rgba(68,43,27,.08); }
    .login-card { padding:32px; }
    .login-card h2 { margin:0 0 8px; font:600 2rem/1.1 'Playfair Display', Georgia, serif; }
    .login-card > p { color:var(--muted); margin:0 0 24px; line-height:1.55; }
    .login-form { display:grid; gap:14px; }
    .field { display:grid; gap:7px; color:#51463d; font-size:.84rem; font-weight:700; }
    .field input, .composer textarea { width:100%; box-sizing:border-box; border:1px solid var(--line); border-radius:13px; padding:13px 14px; background:#fff; color:var(--ink); font:inherit; }
    .field input:focus, .composer textarea:focus { outline:2px solid rgba(189,111,80,.22); border-color:var(--rose); }
    .login-actions { display:grid; gap:10px; margin-top:6px; }
    .button.full { width:100%; justify-content:center; cursor:pointer; }
    button.button { border:0; font:inherit; }
    .divider { display:flex; align-items:center; gap:12px; margin:18px 0; color:var(--muted); font-size:.78rem; text-transform:uppercase; letter-spacing:.1em; }
    .divider::before, .divider::after { content:""; height:1px; background:var(--line); flex:1; }
    .google-button { display:flex; align-items:center; justify-content:center; gap:10px; width:100%; border:1px solid var(--line); background:#fff; color:var(--ink); border-radius:13px; padding:12px; font:600 .94rem 'DM Sans',sans-serif; cursor:pointer; }
    .google-button:hover { border-color:var(--rose); }
    .google-g { font-weight:800; color:#4285f4; font-size:1.2rem; }
    .login-status { min-height:22px; margin:14px 0 0; color:var(--muted); font-size:.88rem; }
    .login-status.error { color:#a33d35; }
    .login-status.success { color:#3d7952; }
    .security-note { display:flex; gap:10px; margin-top:20px; color:var(--muted); font-size:.78rem; line-height:1.5; }
    .security-note span { color:var(--rose); }
    .dashboard { display:none; }
    .dashboard.visible { display:block; }
    .welcome-row { display:flex; align-items:flex-end; justify-content:space-between; gap:20px; margin-bottom:28px; }
    .welcome-row h1 { margin:8px 0 0; font:600 clamp(2.5rem,5vw,4.8rem)/.98 'Playfair Display', Georgia, serif; letter-spacing:-.06em; }
    .welcome-row h1 em { color:var(--rose); font-weight:500; }
    .dashboard-grid { display:grid; grid-template-columns:minmax(0,1.2fr) minmax(280px,.8fr); gap:22px; align-items:start; }
    .dashboard-card { padding:24px; }
    .dashboard-card h2 { margin:0; font:600 1.65rem/1.1 'Playfair Display', Georgia, serif; }
    .dashboard-card > .card-copy { color:var(--muted); margin:8px 0 20px; }
    .chat-card { padding:0; overflow:hidden; }
    .chat-head { display:flex; align-items:center; justify-content:space-between; gap:10px; padding:20px 22px; border-bottom:1px solid var(--line); }
    .chat-head h2 { font-size:1.35rem; }
    .presence { display:flex; align-items:center; gap:7px; color:#3d7952; font-size:.78rem; }
    .presence::before { content:""; width:8px; height:8px; border-radius:50%; background:#55a86c; }
    .messages { min-height:430px; max-height:560px; overflow:auto; padding:22px; display:grid; align-content:start; gap:12px; background:linear-gradient(180deg,#fffaf6,#fcf6ef); }
    .empty-chat { color:var(--muted); text-align:center; padding:80px 20px; }
    .message { max-width:82%; display:grid; gap:5px; }
    .message.mine { justify-self:end; text-align:right; }
    .message-bubble { padding:11px 14px; border-radius:16px 16px 16px 4px; background:#fff; border:1px solid var(--line); text-align:left; line-height:1.45; white-space:pre-wrap; overflow-wrap:anywhere; }
    .message.mine .message-bubble { border-radius:16px 16px 4px 16px; background:#f4ded3; border-color:transparent; }
    .message-meta { color:var(--muted); font-size:.72rem; }
    .message-attachment { margin-top:8px; display:grid; gap:7px; }
    .message-attachment img { max-width:220px; max-height:220px; border-radius:11px; object-fit:cover; }
    .message-attachment audio { max-width:250px; height:36px; }
    .message-attachment a { color:var(--rose-dark); font-size:.82rem; font-weight:700; }
    .composer { padding:16px; border-top:1px solid var(--line); background:#fff; }
    .composer textarea { min-height:66px; resize:vertical; }
    .composer-row { display:flex; align-items:center; justify-content:space-between; gap:10px; margin-top:10px; }
    .composer-tools { display:flex; align-items:center; gap:8px; flex-wrap:wrap; }
    .tool-button { border:1px solid var(--line); background:#fffaf6; color:var(--ink); border-radius:10px; padding:8px 10px; cursor:pointer; font:600 .78rem 'DM Sans',sans-serif; }
    .tool-button.recording { color:#a33d35; border-color:#d98e83; background:#fff0ed; }
    .attachment-label input { display:none; }
    .attachment-name, .recording-status { color:var(--muted); font-size:.76rem; max-width:220px; overflow:hidden; text-overflow:ellipsis; white-space:nowrap; }
    .send-button { border:0; border-radius:11px; padding:10px 16px; background:var(--ink); color:#fff; font:700 .82rem 'DM Sans',sans-serif; cursor:pointer; }
    .send-button:disabled, .tool-button:disabled { opacity:.5; cursor:wait; }
    .side-stack { display:grid; gap:22px; }
    .profile-card { background:linear-gradient(135deg,#29221d,#5b3d2f); color:#fffaf6; }
    .profile-card .eyebrow { color:#e7b39c; }
    .profile-card p { color:#ddc9bd; line-height:1.55; }
    .profile-list { display:grid; gap:11px; margin-top:20px; }
    .profile-item { display:flex; justify-content:space-between; gap:12px; padding-bottom:10px; border-bottom:1px solid rgba(255,255,255,.14); font-size:.88rem; }
    .profile-item span { color:#d9c5b9; }
    .profile-item strong { text-align:right; }
    .feature-list { display:grid; gap:13px; margin-top:18px; }
    .feature-item { display:flex; gap:11px; color:var(--muted); line-height:1.45; font-size:.88rem; }
    .feature-item b { color:var(--rose); }
    .romance-gallery { margin-top:28px; }
    .romance-gallery h2 { margin-bottom:8px; }
    .romance-grid { display:grid; grid-template-columns:repeat(3, minmax(0,1fr)); gap:16px; margin-top:18px; }
    .romance-frame { position:relative; min-height:270px; overflow:hidden; border-radius:18px; background:#3a2822; }
    .romance-frame img { display:block; width:100%; height:100%; min-height:270px; object-fit:contain; object-position:top center; background:#271b18; opacity:.92; }
    .romance-frame::after { content:"♡"; position:absolute; top:12px; right:14px; z-index:1; color:#fff; font-size:1.3rem; text-shadow:0 2px 12px rgba(0,0,0,.5); }
    .romance-frame figcaption { position:absolute; z-index:2; left:12px; right:12px; bottom:12px; padding:11px 12px; border:1px solid rgba(255,255,255,.24); border-radius:12px; color:#fffaf6; background:linear-gradient(180deg,rgba(35,20,16,.08),rgba(35,20,16,.78)); font:500 .78rem/1.35 'DM Sans',sans-serif; }
    .daily-poem { position:relative; overflow:hidden; margin-top:28px; padding:30px; border-radius:22px; color:#fffaf6; background:linear-gradient(135deg,#34241f,#8d5143 52%,#c98368); box-shadow:0 18px 50px rgba(80,43,32,.16); }
    .daily-poem::after { content:"✦"; position:absolute; right:6%; top:8%; color:rgba(255,255,255,.18); font-size:7rem; }
    .daily-poem .eyebrow { color:#f6cfc0; }
    .daily-poem h2 { margin:7px 0 15px; font:600 2rem/1 'Playfair Display',Georgia,serif; }
    .daily-poem blockquote { position:relative; z-index:1; max-width:760px; margin:0; white-space:pre-line; font:500 1.3rem/1.45 'Playfair Display',Georgia,serif; }
    .daily-poem small { display:block; position:relative; z-index:1; margin-top:18px; color:#f6cfc0; text-transform:uppercase; letter-spacing:.1em; }
    [data-aos] { opacity:0; transform:translateY(24px); transition:opacity .9s ease, transform .9s cubic-bezier(.2,.75,.25,1); }
    [data-aos].aos-animate { opacity:1; transform:none; }
    [data-aos-delay="80"] { transition-delay:.08s; }
    [data-aos-delay="140"] { transition-delay:.14s; }
    .hero-poem { margin:0 0 28px; padding:22px 24px; border-left:2px solid var(--rose); border-radius:0 18px 18px 0; background:rgba(255,250,246,.72); box-shadow:0 12px 35px rgba(80,43,32,.07); }
    .hero-poem blockquote { min-height:58px; margin:8px 0 10px; white-space:pre-line; color:#6d4034; font:500 clamp(1.15rem,2vw,1.55rem)/1.4 'Playfair Display',Georgia,serif; }
    .hero-poem-date { color:#a46b59; font-size:.72rem; letter-spacing:.12em; text-transform:uppercase; }
    .about-landing { margin:0 0 30px; padding:42px 24px; border:1px solid rgba(130,75,62,.12); border-radius:26px; text-align:center; background:rgba(255,250,246,.7); box-shadow:0 18px 55px rgba(80,43,32,.07); }
    .about-landing h2 { margin:8px 0 12px; font:600 clamp(2rem,4vw,3.2rem)/1 'Playfair Display',Georgia,serif; }
    .about-landing p:last-child { max-width:620px; margin:0 auto; color:var(--muted); line-height:1.7; }
    .rose-portrait { position:relative; width:min(250px,68vw); aspect-ratio:1; margin:12px auto 28px; }
    .rose-portrait::before { content:""; position:absolute; inset:16px; border:1px solid rgba(189,111,80,.45); border-radius:50%; box-shadow:0 0 0 10px rgba(189,111,80,.08), 0 18px 45px rgba(80,43,32,.16); }
    .rose-portrait img { position:relative; z-index:1; display:block; width:100%; height:100%; border:7px solid #fffaf6; border-radius:50%; object-fit:contain; object-position:top center; background:#271b18; box-shadow:0 16px 40px rgba(80,43,32,.2); cursor:zoom-in; }
    .rose-ring { position:absolute; inset:-22px; z-index:2; pointer-events:none; }
    .rose-ring span { position:absolute; color:#a94e52; font-size:1.4rem; filter:drop-shadow(0 3px 4px rgba(76,28,35,.18)); }
    .rose-ring span:nth-child(1) { top:-5px; left:calc(50% - 12px); }
    .rose-ring span:nth-child(2) { top:10%; right:5%; transform:rotate(45deg); }
    .rose-ring span:nth-child(3) { top:calc(50% - 12px); right:-7px; transform:rotate(90deg); }
    .rose-ring span:nth-child(4) { bottom:10%; right:5%; transform:rotate(135deg); }
    .rose-ring span:nth-child(5) { bottom:-5px; left:calc(50% - 12px); transform:rotate(180deg); }
    .rose-ring span:nth-child(6) { bottom:10%; left:5%; transform:rotate(225deg); }
    .rose-ring span:nth-child(7) { top:calc(50% - 12px); left:-7px; transform:rotate(270deg); }
    .rose-ring span:nth-child(8) { top:10%; left:5%; transform:rotate(315deg); }
    .image-modal[hidden] { display:none; }
    .image-modal { position:fixed; inset:0; z-index:180; display:grid; place-items:center; padding:18px; background:rgba(38,24,21,.82); backdrop-filter:blur(10px); }
    .image-modal-card { position:relative; width:min(920px,100%); max-height:calc(100vh - 36px); overflow:auto; border:1px solid rgba(255,255,255,.22); border-radius:24px; background:#fffaf6; box-shadow:0 24px 100px rgba(20,10,8,.42); }
    .image-modal-media { display:flex; align-items:flex-start; justify-content:center; min-height:160px; max-height:72vh; overflow:auto; background:#271b18; }
    .image-modal-media img { display:block; width:auto; max-width:100%; height:auto; max-height:72vh; object-fit:contain; object-position:top center; }
    .image-modal-copy { padding:24px 26px 28px; }
    .image-modal-copy h2 { margin:6px 0 8px; font:600 clamp(1.8rem,4vw,2.8rem)/1 'Playfair Display',Georgia,serif; }
    .image-modal-copy p { margin:8px 0 0; color:var(--muted); line-height:1.65; }
    .image-modal-copy .modal-praise { color:var(--rose-dark); font:500 1.08rem/1.5 'Playfair Display',Georgia,serif; }
    .modal-close { position:absolute; top:12px; right:12px; z-index:2; width:40px; height:40px; border:1px solid rgba(255,255,255,.35); border-radius:50%; color:#fff; background:rgba(38,24,21,.55); font-size:1.5rem; cursor:pointer; }
    .modal-close:hover, .modal-close:focus-visible { background:#a94e52; outline:none; }
    body[data-theme="moonlit"] { --ink:#f7e7e2; --muted:#d1b7bc; --cream:#17131d; --paper:#2a202d; --rose:#df9aab; --rose-dark:#d38b9b; --line:rgba(255,232,225,.18); background:radial-gradient(circle at 10% 0%,#47304e 0 18%,transparent 44%),linear-gradient(135deg,#17131d,#241a29 52%,#322037); color:var(--ink); }
    body[data-theme="garden"] { --ink:#24322d; --muted:#667970; --cream:#eef3ec; --paper:#fbfdf8; --rose:#9a6b58; --rose-dark:#805645; --line:rgba(36,50,45,.16); background:radial-gradient(circle at 10% 0%,#f5e6d6 0 18%,transparent 44%),linear-gradient(135deg,#eef3ec,#e4eee4 52%,#faf5ea); color:var(--ink); }
    body[data-theme="sunset"] { --ink:#3c241e; --muted:#846154; --cream:#fff0e6; --paper:#fffaf5; --rose:#c45c4a; --rose-dark:#a64b3d; --line:rgba(60,36,30,.15); background:radial-gradient(circle at 10% 0%,#ffe0c4 0 18%,transparent 44%),linear-gradient(135deg,#fff0e6,#f8d8c9 52%,#fff8ed); color:var(--ink); }
    body[data-theme="moonlit"] .app-header, body[data-theme="moonlit"] .login-card, body[data-theme="moonlit"] .dashboard-card:not(.profile-card), body[data-theme="moonlit"] .about-landing { background-color:#2a202d; color:var(--ink); }
    body[data-theme="garden"] .app-header, body[data-theme="garden"] .login-card, body[data-theme="garden"] .dashboard-card:not(.profile-card), body[data-theme="garden"] .about-landing { background-color:#fbfdf8; }
    #roseShower { position:fixed; inset:0; z-index:100; overflow:hidden; pointer-events:none; }
    .falling-rose { position:absolute; top:-60px; font-size:clamp(1.4rem,3vw,2.4rem); filter:drop-shadow(0 5px 5px rgba(76,28,35,.22)); animation:roseFall var(--fall-time) cubic-bezier(.2,.65,.35,1) forwards; }
    @keyframes roseFall { 0% { opacity:0; transform:translate3d(0,-40px,0) rotate(0deg) scale(.7); } 12% { opacity:1; } 100% { opacity:0; transform:translate3d(var(--drift),110vh,0) rotate(var(--spin)) scale(1.15); } }
    .love-button { position:absolute; top:9px; right:9px; z-index:3; width:38px; height:38px; border:1px solid rgba(255,255,255,.35); border-radius:50%; color:#fff; background:rgba(80,35,28,.28); font-size:1.5rem; line-height:1; cursor:pointer; backdrop-filter:blur(5px); transition:transform .2s ease, background .2s ease; }
    .love-button:hover, .love-button:focus-visible { transform:scale(1.12); background:rgba(164,65,75,.72); outline:none; }
    .romance-frame .love-button { top:9px; }
    @media (max-width:850px) { .auth-layout, .dashboard-grid { grid-template-columns:1fr; } .auth-copy { padding-top:20px; } .auth-copy h1 { font-size:3.5rem; } .welcome-row { align-items:flex-start; flex-direction:column; } .romance-grid { grid-template-columns:1fr 1fr; } }
    @media (max-width:560px) { .app-header { padding:16px 20px; } .signed-user { display:none; } .app-main { width:min(100% - 28px, 1180px); padding-top:28px; } .login-card, .dashboard-card { border-radius:20px; } .login-card { padding:22px; } .messages { min-height:390px; padding:15px; } .message { max-width:92%; } .theme-button { min-width:46px; padding:7px; } .theme-button-copy { display:none; } .theme-panel { right:-8px; } }
  </style>
</head>
<body data-theme="rose-letter">
<div class="app-shell">
  <header class="app-header">
    <a class="app-brand" href="index.php"><span class="app-brand-mark">K</span><span><strong>Kenechukwu</strong><small>for Mara</small></span></a>
    <div class="app-header-actions"><div class="theme-control"><label class="theme-picker">Mood <select id="themeSelect" aria-label="Choose Mara’s room theme"><option value="rose-letter">Rose letter</option><option value="moonlit">Moonlit vow</option><option value="garden">Quiet garden</option><option value="sunset">Golden sunset</option></select></label><button class="theme-button" id="themeButton" type="button" aria-expanded="false" aria-controls="themePanel"><span class="theme-button-icon" id="themeButtonIcon">🌹</span><span class="theme-button-copy"><small>Room mood</small><strong id="themeButtonLabel">Rose letter</strong></span><span class="theme-button-chevron">⌄</span></button><div class="theme-panel" id="themePanel" hidden><div class="theme-panel-head"><div><p>SET THE ROOM’S MOOD</p><strong>Choose Mara’s atmosphere</strong></div><button class="theme-panel-close" id="themePanelClose" type="button" aria-label="Close mood board">×</button></div><div class="theme-grid"><button class="theme-option" type="button" data-theme-choice="rose-letter" data-theme-icon="🌹" data-theme-label="Rose letter"><span class="theme-option-icon">🌹</span><span class="theme-option-copy"><strong>Rose letter</strong><small>Warm paper, blush light, and soft confessions.</small></span><span class="theme-swatches"><i></i><i></i><i></i></span></button><button class="theme-option" type="button" data-theme-choice="moonlit" data-theme-icon="🌙" data-theme-label="Moonlit vow"><span class="theme-option-icon">🌙</span><span class="theme-option-copy"><strong>Moonlit vow</strong><small>Deep plum, starlight, and midnight romance.</small></span><span class="theme-swatches"><i></i><i></i><i></i></span></button><button class="theme-option" type="button" data-theme-choice="garden" data-theme-icon="🌿" data-theme-label="Quiet garden"><span class="theme-option-icon">🌿</span><span class="theme-option-copy"><strong>Quiet garden</strong><small>Sage calm, fresh air, and gentle mornings.</small></span><span class="theme-swatches"><i></i><i></i><i></i></span></button><button class="theme-option" type="button" data-theme-choice="sunset" data-theme-icon="☀️" data-theme-label="Golden sunset"><span class="theme-option-icon">☀️</span><span class="theme-option-copy"><strong>Golden sunset</strong><small>Apricot glow, warm skies, and golden-hour love.</small></span><span class="theme-swatches"><i></i><i></i><i></i></span></button></div></div></div><span class="signed-user" id="headerUser"></span><button class="button ghost" id="logoutButton" type="button" hidden>Leave our room</button></div>
  </header>
  <main class="app-main">
    <section class="auth-layout" id="authView">
      <div class="auth-copy"><div class="hero-poem" data-aos="fade-up"><p class="eyebrow">A POEM FOR MARA, TODAY</p><blockquote id="heroPoem"><?= htmlspecialchars((string) $todayPoem['text'], ENT_QUOTES) ?></blockquote><span class="hero-poem-date" id="heroPoemDate">One of 200 confessions · chosen for Mara today</span></div><p class="eyebrow">A PRIVATE ROOM FOR MARA</p><h1>A softer place<br><em>to stay.</em></h1><p class="lede">Every frame, message, voice note, and little piece of this room exists because Mara deserves to be admired, remembered, and loved loudly.</p></div>
      <div class="login-card"><p class="eyebrow">WELCOME TO MARA’S ROOM</p><h2>Open our little world</h2><p>Use the private access made for this room, or enter with the authorized Google account linked to Romeo.</p>
        <form class="login-form" id="loginForm"><label class="field">Username<input name="username" autocomplete="username" required placeholder="romeo or juliet"></label><label class="field">Password<input name="password" type="password" autocomplete="current-password" required placeholder="Your private password"></label><div class="login-actions"><button class="button primary full" type="submit">Open dashboard <span>↗</span></button></div></form>
        <div class="divider">or</div><button class="google-button" id="googleButton" type="button"><span class="google-g">G</span> Enter with Google</button><p class="login-status" id="loginStatus" role="status"></p><p class="security-note"><span>✦</span> This room is protected with salted passwords, database-backed sessions, CSRF protection, and HttpOnly cookies.</p>
      </div>
    </section>
    <section class="about-landing" id="aboutLanding" data-aos="fade-up">
      <p class="eyebrow">ABOUT US · A STORY THAT STARTS WITH MARA</p>
      <div class="rose-portrait"><img src="assets/aistudio/IMG-20261222-WA0095_a108fbd5.jpg" alt="Mara, surrounded by love" data-modal-title="The centre of our story" data-modal-description="Everything here begins with the way Mara turns an ordinary moment into something worth keeping close." data-modal-praise="Mara, you are the reason this little world has colour, warmth, and a heartbeat."><div class="rose-ring" aria-hidden="true"><span>🌹</span><span>🌹</span><span>🌹</span><span>🌹</span><span>🌹</span><span>🌹</span><span>🌹</span><span>🌹</span></div></div>
      <h2>Our little world, made around you.</h2>
      <p>Every frame, message, and poem in this room begins with the same truth: Mara is beautiful in motion, unforgettable in every colour, and loved in all the details that make her completely herself.</p>
    </section>

    <section class="dashboard" id="dashboardView">
      <div class="welcome-row"><div><p class="eyebrow">MARA’S PRIVATE ROOM</p><h1>Hello, <em id="welcomeName">Romeo</em>.</h1></div><p class="section-note">The room made for Mara<br>is open.</p></div>
      <div class="dashboard-grid">
        <section class="dashboard-card chat-card"><div class="chat-head"><div><p class="eyebrow">A LINE TO JULIET</p><h2 id="chatTitle">Chat with Juliet</h2></div><span class="presence">Only us</span></div><div class="messages" id="messages"><div class="empty-chat">Your love notes are waiting. Send a message, a picture, or a voice note.</div></div><form class="composer" id="messageForm"><textarea id="messageBody" name="body" maxlength="4000" placeholder="Write something soft…"></textarea><div class="composer-row"><div class="composer-tools"><label class="tool-button attachment-label">Attach<input id="attachmentInput" type="file" accept="image/*,audio/*,.pdf,.txt"></label><button class="tool-button" id="recordButton" type="button">Record voice</button><span class="attachment-name" id="attachmentName"></span><span class="recording-status" id="recordingStatus"></span></div><button class="send-button" id="sendButton" type="submit">Send</button></div></form></section>
        <aside class="side-stack"><section class="dashboard-card profile-card"><p class="eyebrow">YOUR PLACE IN HER STORY</p><h2 id="profileName">Romeo</h2><p id="profileCopy">Your room is connected to the private conversation with Mara.</p><div class="profile-list"><div class="profile-item"><span>Username</span><strong id="profileUsername">romeo</strong></div><div class="profile-item"><span>Access</span><strong>Only you and Mara</strong></div><div class="profile-item"><span>Memory box</span><strong>Kept safely</strong></div></div></section><section class="dashboard-card"><p class="eyebrow">MADE FOR MARA</p><h2>Keep it close</h2><div class="feature-list"><div class="feature-item"><b>✦</b><span>Send words, pictures, documents, and voice recordings.</span></div><div class="feature-item"><b>✦</b><span>Every message and attachment stays inside this little room.</span></div><div class="feature-item"><b>✦</b><span>Only the two people in this love story can read the conversation.</span></div></div></section></aside>
      </div>
      <section class="dashboard-card romance-gallery" data-aos="fade-up"><p class="eyebrow">MARA, THIS IS FOR YOU</p><h2>Every frame deserves a praise.</h2><p class="card-copy">Your dressing, your colours, and the way you carry yourself keep turning photographs into love letters.</p><div class="romance-grid">
        <figure class="romance-frame" data-aos="fade-up"><img src="assets/aistudio/IMG-20261222-WA0063_d4f3ed97.jpg" alt="Mara in terracotta tones" data-modal-title="Terracotta morning" data-modal-description="A sunlit portrait with the kind of warmth Mara carries into every room." data-modal-praise="That terracotta tone was made for you; your dressing has its own sunrise."><figcaption>That terracotta tone was made for you; your dressing has its own sunrise.</figcaption><button class="love-button" type="button" aria-label="Send roses to Mara">♡</button></figure>
        <figure class="romance-frame" data-aos="fade-up" data-aos-delay="80"><img src="assets/aistudio/IMG-20261222-WA0065_a6382c42.jpg" alt="Mara in golden light" data-modal-title="Golden hour, Mara’s way" data-modal-description="A little light, a little laughter, and Mara making elegance feel effortless." data-modal-praise="Your golden-hour styling is proof that elegance can laugh."><figcaption>Your golden-hour styling is proof that elegance can laugh.</figcaption><button class="love-button" type="button" aria-label="Send roses to Mara">♡</button></figure>
        <figure class="romance-frame" data-aos="fade-up" data-aos-delay="140"><img src="assets/aistudio/IMG-20261222-WA0072_a64b4d51.jpg" alt="Mara in blue stripes" data-modal-title="Blue stripe serenity" data-modal-description="The blue brings calm, but Mara’s confidence is what gives this frame its quiet power." data-modal-praise="The blue stripes look lovely, but your calm confidence is the real pattern."><figcaption>The blue stripes look lovely, but your calm confidence is the real pattern.</figcaption><button class="love-button" type="button" aria-label="Send roses to Mara">♡</button></figure>
        <figure class="romance-frame" data-aos="fade-up"><img src="assets/aistudio/IMG-20261222-WA0074_0e1b9a94.jpg" alt="Mara in a soft glow" data-modal-title="Soft glow, strong heart" data-modal-description="A portrait of Mara’s softness without ever mistaking it for anything less than strength." data-modal-praise="You wear softness like a crown, and every camera knows it."><figcaption>You wear softness like a crown, and every camera knows it.</figcaption><button class="love-button" type="button" aria-label="Send roses to Mara">♡</button></figure>
        <figure class="romance-frame" data-aos="fade-up" data-aos-delay="80"><img src="assets/aistudio/IMG-20261222-WA0079_a60eeb5a.jpg" alt="Mara in denim" data-modal-title="The denim smile" data-modal-description="Nothing overdone, nothing borrowed—just Mara being unforgettable in the most natural way." data-modal-praise="That denim look is effortless; your smile is the detail nobody can copy."><figcaption>That denim look is effortless; your smile is the detail nobody can copy.</figcaption><button class="love-button" type="button" aria-label="Send roses to Mara">♡</button></figure>
        <figure class="romance-frame" data-aos="fade-up" data-aos-delay="140"><img src="assets/aistudio/IMG-20261222-WA0082_d8e72bb0.jpg" alt="Mara in rust chic" data-modal-title="Rust chic confession" data-modal-description="A bold colour story softened by the grace Mara brings to everything she wears." data-modal-praise="Rust chic on you is not a colour; it is a whole confession of taste."><figcaption>Rust chic on you is not a colour; it is a whole confession of taste.</figcaption><button class="love-button" type="button" aria-label="Send roses to Mara">♡</button></figure>
      </div></section>
      <section class="daily-poem" data-aos="fade-up"><p class="eyebrow">THE DAILY CONFESSION</p><h2><?= htmlspecialchars((string) $todayPoem['title'], ENT_QUOTES) ?></h2><blockquote><?= htmlspecialchars((string) $todayPoem['text'], ENT_QUOTES) ?></blockquote><small>One of 200 poems, chosen for Mara today.</small></section>
    </section>
  </main>
</div>
<div id="roseShower" aria-hidden="true"></div>
<div class="image-modal" id="imageModal" hidden role="dialog" aria-modal="true" aria-labelledby="modalTitle">
  <div class="image-modal-backdrop" data-modal-close></div>
  <div class="image-modal-card"><button class="modal-close" type="button" aria-label="Close image" data-modal-close>×</button><div class="image-modal-media"><img id="modalImage" alt=""></div><div class="image-modal-copy"><p class="eyebrow">A CLOSER LOOK AT MARA</p><h2 id="modalTitle"></h2><p id="modalDescription"></p><p class="modal-praise" id="modalPraise"></p></div></div>
</div>
<script type="module" nonce="<?= htmlspecialchars($cspNonce, ENT_QUOTES) ?>">
  import { initializeApp } from 'https://www.gstatic.com/firebasejs/11.10.0/firebase-app.js';
  import { getAuth, GoogleAuthProvider, signInWithPopup } from 'https://www.gstatic.com/firebasejs/11.10.0/firebase-auth.js';
  const firebaseConfig={apiKey:'AIzaSyCS460AWiT-vG9E9-idJ35ybgggmJXsvUA',authDomain:'gen-lang-client-0927879409.firebaseapp.com',projectId:'gen-lang-client-0927879409',storageBucket:'gen-lang-client-0927879409.firebasestorage.app',messagingSenderId:'10458234000',appId:'1:10458234000:web:3087390a6107d924d8ec15'};
  const firebaseAuth=getAuth(initializeApp(firebaseConfig)), googleProvider=new GoogleAuthProvider();
  const authView=document.querySelector('#authView'), aboutLanding=document.querySelector('#aboutLanding'), dashboardView=document.querySelector('#dashboardView'), themeSelect=document.querySelector('#themeSelect'), themeButton=document.querySelector('#themeButton'), themeButtonIcon=document.querySelector('#themeButtonIcon'), themeButtonLabel=document.querySelector('#themeButtonLabel'), themePanel=document.querySelector('#themePanel'), themePanelClose=document.querySelector('#themePanelClose'), loginForm=document.querySelector('#loginForm'), loginStatus=document.querySelector('#loginStatus'), googleButton=document.querySelector('#googleButton'), logoutButton=document.querySelector('#logoutButton'), headerUser=document.querySelector('#headerUser'), welcomeName=document.querySelector('#welcomeName'), profileName=document.querySelector('#profileName'), profileUsername=document.querySelector('#profileUsername'), chatTitle=document.querySelector('#chatTitle'), messages=document.querySelector('#messages'), messageForm=document.querySelector('#messageForm'), messageBody=document.querySelector('#messageBody'), attachmentInput=document.querySelector('#attachmentInput'), attachmentName=document.querySelector('#attachmentName'), recordButton=document.querySelector('#recordButton'), recordingStatus=document.querySelector('#recordingStatus'), sendButton=document.querySelector('#sendButton');
  let me=null, partner=null, csrfToken='', pollTimer=null, recorder=null, recordingChunks=[], queuedRecording=null;
  function setTheme(theme){const option=document.querySelector(`.theme-option[data-theme-choice="${theme}"]`)||document.querySelector('.theme-option[data-theme-choice="rose-letter"]');const value=option.dataset.themeChoice;themeSelect.value=value;document.body.dataset.theme=value;themeButtonIcon.textContent=option.dataset.themeIcon;themeButtonLabel.textContent=option.dataset.themeLabel;document.querySelectorAll('.theme-option').forEach((item)=>item.classList.toggle('selected',item===option));localStorage.setItem('mara-theme',value);}
  const savedTheme=localStorage.getItem('mara-theme')||'rose-letter'; setTheme(savedTheme);
  themeSelect.addEventListener('change',()=>setTheme(themeSelect.value));
  themeButton.addEventListener('click',()=>{themePanel.hidden=!themePanel.hidden;themeButton.setAttribute('aria-expanded',String(!themePanel.hidden));});
  themePanelClose.addEventListener('click',()=>{themePanel.hidden=true;themeButton.setAttribute('aria-expanded','false');});
  document.addEventListener('click',(event)=>{if(!event.target.closest('.theme-control')){themePanel.hidden=true;themeButton.setAttribute('aria-expanded','false');}});
  document.querySelectorAll('.theme-option').forEach((option)=>option.addEventListener('click',()=>{setTheme(option.dataset.themeChoice);themePanel.hidden=true;themeButton.setAttribute('aria-expanded','false');}));
  const api=async(route, options={})=>{ const headers=new Headers(options.headers||{}); headers.set('Accept','application/json'); if(csrfToken)headers.set('X-CSRF-Token',csrfToken); const response=await fetch(`api.php?route=${route}`,{...options,headers,credentials:'same-origin'}); const data=await response.json().catch(()=>({error:'The server returned an invalid response.'})); if(!response.ok)throw new Error(data.error||'Request failed.'); return data; };
  const setStatus=(text,type='')=>{loginStatus.textContent=text;loginStatus.className=`login-status ${type}`;};
  const escapeHtml=(value)=>String(value).replace(/[&<>'"]/g,(c)=>({'&':'&amp;','<':'&lt;','>':'&gt;',"'":'&#39;','"':'&quot;'}[c]));
  const formatTime=(stamp)=>new Intl.DateTimeFormat(undefined,{hour:'numeric',minute:'2-digit',month:'short',day:'numeric'}).format(new Date(stamp*1000));
  const imageModal=document.querySelector('#imageModal'), modalImage=document.querySelector('#modalImage'), modalTitle=document.querySelector('#modalTitle'), modalDescription=document.querySelector('#modalDescription'), modalPraise=document.querySelector('#modalPraise');
  function openImageModal(image){ modalImage.src=image.currentSrc||image.src; modalImage.alt=image.alt||'Mara'; modalTitle.textContent=image.dataset.modalTitle||image.alt||'A moment for Mara'; modalDescription.textContent=image.dataset.modalDescription||'A beautiful moment kept close because Mara makes every frame feel like a love letter.'; modalPraise.textContent=image.dataset.modalPraise||'Mara, you make this image worth returning to.'; imageModal.hidden=false; document.body.style.overflow='hidden'; }
  function closeImageModal(){ imageModal.hidden=true; modalImage.removeAttribute('src'); document.body.style.overflow=''; }
  document.addEventListener('click',(event)=>{ const image=event.target.closest('img[data-modal-title]'); if(image)openImageModal(image); if(event.target.closest('[data-modal-close]'))closeImageModal(); });
  document.addEventListener('keydown',(event)=>{ if(event.key==='Escape'&&!imageModal.hidden)closeImageModal(); });
  function showDashboard(data){ me=data.user; partner=data.partner; csrfToken=data.csrfToken||''; authView.style.display='none'; aboutLanding.style.display='none'; dashboardView.classList.add('visible'); dashboardView.querySelectorAll('[data-aos]').forEach((element)=>element.classList.add('aos-animate')); logoutButton.hidden=false; headerUser.textContent=`${me.displayName} · @${me.username}`; welcomeName.textContent=me.displayName; profileName.textContent=me.displayName; profileUsername.textContent=me.username; chatTitle.textContent=`Chat with ${partner.displayName}`; refreshMessages(); clearInterval(pollTimer); pollTimer=setInterval(refreshMessages,2500); }
  function showLogin(){ me=null;partner=null;csrfToken='';authView.style.display='grid';aboutLanding.style.display='block';dashboardView.classList.remove('visible');logoutButton.hidden=true;headerUser.textContent='';clearInterval(pollTimer); }
  async function bootstrap(){try{const data=await api('me');if(data.user)showDashboard({...data,partner:data.partner});else showLogin();}catch(error){showLogin();}}
  loginForm.addEventListener('submit',async(event)=>{event.preventDefault();setStatus('Opening your private room…');const form=new FormData(loginForm);try{const data=await api('login',{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify({username:form.get('username'),password:form.get('password')})});showDashboard({...data,partner:data.partner});setStatus('');}catch(error){setStatus(error.message,'error');}});
  googleButton.addEventListener('click',async()=>{setStatus('Opening Google sign-in…');try{const credential=await signInWithPopup(firebaseAuth,googleProvider);const idToken=await credential.user.getIdToken();const data=await api('google-login',{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify({idToken})});showDashboard({...data,partner:data.partner});setStatus('');}catch(error){setStatus(error.message||'Google sign-in was not completed.','error');}});
  logoutButton.addEventListener('click',async()=>{try{await api('logout',{method:'POST'});}finally{showLogin();}});
  async function refreshMessages(){if(!me||!partner)return;try{const data=await api(`messages&with=${partner.id}`);renderMessages(data.messages||[]);}catch(error){if(error.message.includes('Authentication'))showLogin();}}
  function renderMessages(items){const wasNearBottom=messages.scrollHeight-messages.scrollTop-messages.clientHeight<100;if(items.length===0){messages.innerHTML='<div class="empty-chat">Your love notes are waiting. Send a message, a picture, or a voice note.</div>';return;}messages.innerHTML=items.map((item)=>{const mine=item.senderId===me.id;let attachment='';if(item.attachmentUrl){if(item.kind==='image')attachment=`<div class="message-attachment"><a href="${item.attachmentUrl}" target="_blank" rel="noopener"><img src="${item.attachmentUrl}" alt="${escapeHtml(item.attachmentName||'Image attachment')}"></a></div>`;else if(item.kind==='audio')attachment=`<div class="message-attachment"><audio controls preload="metadata" src="${item.attachmentUrl}"></audio><a href="${item.attachmentUrl}" download="${escapeHtml(item.attachmentName||'voice-note.webm')}">Download voice note</a></div>`;else attachment=`<div class="message-attachment"><a href="${item.attachmentUrl}" target="_blank" rel="noopener">Download ${escapeHtml(item.attachmentName||'attachment')}</a></div>`;}return `<article class="message ${mine?'mine':''}"><span class="message-meta">${escapeHtml(item.senderName)} · ${formatTime(item.createdAt)}</span><div class="message-bubble">${escapeHtml(item.body)}${attachment}</div></article>`;}).join('');if(wasNearBottom)messages.scrollTop=messages.scrollHeight;}
  attachmentInput.addEventListener('change',()=>{queuedRecording=null;attachmentName.textContent=attachmentInput.files[0]?.name||'';recordingStatus.textContent='';});
  recordButton.addEventListener('click',async()=>{if(recorder?.state==='recording'){recorder.stop();return;}try{const stream=await navigator.mediaDevices.getUserMedia({audio:true});recordingChunks=[];recorder=new MediaRecorder(stream);recorder.ondataavailable=(event)=>{if(event.data.size)recordingChunks.push(event.data);};recorder.onstop=()=>{stream.getTracks().forEach((track)=>track.stop());queuedRecording=new File(recordingChunks,`voice-${Date.now()}.webm`,{type:recorder.mimeType||'audio/webm'});attachmentInput.value='';attachmentName.textContent='';recordingStatus.textContent='Voice note ready';recordButton.classList.remove('recording');recordButton.textContent='Record voice';};recorder.start();recordButton.classList.add('recording');recordButton.textContent='Stop recording';recordingStatus.textContent='Recording…';}catch(error){recordingStatus.textContent='Microphone permission is required.';}});
  messageForm.addEventListener('submit',async(event)=>{event.preventDefault();if(!partner)return;const body=messageBody.value.trim(), file=queuedRecording||attachmentInput.files[0];if(!body&&!file)return;sendButton.disabled=true;const form=new FormData();form.set('recipientId',String(partner.id));form.set('body',body);if(file)form.set('attachment',file);try{await api('send-message',{method:'POST',body:form});messageBody.value='';attachmentInput.value='';attachmentName.textContent='';recordingStatus.textContent='';queuedRecording=null;await refreshMessages();}catch(error){recordingStatus.textContent=error.message;}finally{sendButton.disabled=false;}});
  function showerRoses(target){ const box=document.querySelector('#roseShower'); if(!box)return; const rect=target?.getBoundingClientRect(); const origin=rect ? rect.left+rect.width/2 : innerWidth/2; for(let index=0;index<30;index+=1){ const rose=document.createElement('span'); rose.className='falling-rose'; rose.textContent='🌹'; rose.style.left=`${Math.max(0,Math.min(innerWidth,origin+(Math.random()-.5)*260))}px`; rose.style.setProperty('--drift',`${(Math.random()-.5)*260}px`); rose.style.setProperty('--spin',`${(Math.random()-.5)*720}deg`); rose.style.setProperty('--fall-time',`${2.5+Math.random()*2.5}s`); rose.style.animationDelay=`${Math.random()*.55}s`; box.appendChild(rose); setTimeout(()=>rose.remove(),6000); } }
  document.addEventListener('click',(event)=>{ const trigger=event.target.closest('.love-button'); if(trigger)showerRoses(trigger); });
  const animated=document.querySelectorAll('[data-aos]'); const observer=new IntersectionObserver((entries)=>entries.forEach((entry)=>{ if(entry.isIntersecting){entry.target.classList.add('aos-animate');observer.unobserve(entry.target);} }),{threshold:.12}); animated.forEach((element)=>observer.observe(element));
  const heroPoem=document.querySelector('#heroPoem'); if(heroPoem){ const text=heroPoem.textContent; heroPoem.textContent=''; [...text].forEach((character,index)=>setTimeout(()=>{heroPoem.textContent+=character;},index*45)); }
  function scheduleDailyPoemReload(){ const now=new Date(); const nextMidnight=new Date(now.getFullYear(),now.getMonth(),now.getDate()+1).getTime()+500; setTimeout(()=>window.location.reload(),Math.max(1000,nextMidnight-Date.now())); }
  scheduleDailyPoemReload();
  bootstrap();
</script>
</body>
</html>
