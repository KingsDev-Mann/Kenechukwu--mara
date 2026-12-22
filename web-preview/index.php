<?php
declare(strict_types=1);

$frames = [
    ['title' => 'Terracotta Morning', 'category' => 'Warm', 'image' => 'IMG-20261222-WA0063_d4f3ed97.jpg', 'story' => 'A soft, sunlit frame made for slow mornings.'],
    ['title' => 'Golden Hour', 'category' => 'Glow', 'image' => 'IMG-20261222-WA0065_a6382c42.jpg', 'story' => 'Light, laughter, and a little bit of magic.'],
    ['title' => 'Blue Stripe', 'category' => 'Editorial', 'image' => 'IMG-20261222-WA0072_a64b4d51.jpg', 'story' => 'A calm blue pause in the middle of a busy day.'],
    ['title' => 'Soft Glow', 'category' => 'Glow', 'image' => 'IMG-20261222-WA0074_0e1b9a94.jpg', 'story' => 'The kind of smile that changes the whole room.'],
    ['title' => 'Denim Smile', 'category' => 'Casual', 'image' => 'IMG-20261222-WA0079_a60eeb5a.jpg', 'story' => 'Unposed, unhurried, completely Mara.'],
    ['title' => 'Rust Chic', 'category' => 'Editorial', 'image' => 'IMG-20261222-WA0082_d8e72bb0.jpg', 'story' => 'A bold colour story with a gentle centre.'],
    ['title' => 'Floral Light', 'category' => 'Warm', 'image' => 'IMG-20261222-WA0085_48f4e210.jpg', 'story' => 'A frame worth returning to.'],
    ['title' => 'Serene', 'category' => 'Calm', 'image' => 'IMG-20261222-WA0089_aa3bd954.jpg', 'story' => 'Stillness, captured.'],
];

$query = trim((string) ($_GET['q'] ?? ''));
$category = (string) ($_GET['category'] ?? 'All');
$categories = ['All', 'Warm', 'Glow', 'Editorial', 'Casual', 'Calm'];
$visibleFrames = array_values(array_filter($frames, static function (array $frame) use ($query, $category): bool {
    $matchesCategory = $category === 'All' || $frame['category'] === $category;
    $haystack = strtolower($frame['title'] . ' ' . $frame['story'] . ' ' . $frame['category']);
    return $matchesCategory && ($query === '' || str_contains($haystack, strtolower($query)));
}));
?>
<!doctype html>
<html lang="en">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Kenechukwu — Mara Gallery</title>
    <meta name="description" content="A preview of Kenechukwu, a visual gallery celebrating Mara.">
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=DM+Sans:wght@400;500;600;700&family=Playfair+Display:wght@500;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="style.css">
</head>
<body>
<div class="shell">
    <header class="topbar">
        <a class="brand" href="index.php"><span class="brand-mark">K</span><span><strong>Kenechukwu</strong><small>for Mara</small></span></a>
        <nav class="desktop-nav" aria-label="Primary navigation"><a class="active" href="index.php">Gallery</a><a href="#poetry">Poetry</a><a href="#studio">Studio</a><a href="#profile">Profile</a></nav>
        <a class="sign-in" href="#sign-in">Sign in <span>↗</span></a>
    </header>

    <main>
        <section class="hero">
            <div><p class="eyebrow">PREVIEW MODE · LOCAL GALLERY ONLY</p><h1>A living gallery<br><em>for Mara.</em></h1><p class="lede">A warm visual journal of light, joy, and the little frames worth keeping.</p><div class="hero-actions"><a class="button primary" href="#gallery">Explore the gallery <span>↓</span></a><a class="button ghost" href="#poetry">Read today’s verse</a></div></div>
            <div class="hero-card"><img src="assets/aistudio/IMG-20261222-WA0095_a108fbd5.jpg" alt="Mara in warm golden light"><span class="hero-card-label">Featured frame <b>✦</b></span></div>
        </section>

        <section class="gallery-section" id="gallery">
            <div class="section-heading"><div><p class="eyebrow">THE COLLECTION</p><h2>Frames with a story</h2></div><p class="section-note">Sortable visual moments,<br>made to be revisited.</p></div>
            <form class="toolbar" method="get" action="index.php"><label class="search"><span>⌕</span><input name="q" value="<?= htmlspecialchars($query, ENT_QUOTES) ?>" placeholder="Search frames, moods, stories…"></label><div class="filters" aria-label="Filter gallery"><?php foreach ($categories as $item): ?><button class="filter <?= $category === $item ? 'selected' : '' ?>" type="submit" name="category" value="<?= htmlspecialchars($item, ENT_QUOTES) ?>"><?= htmlspecialchars($item) ?></button><?php endforeach; ?></div></form>
            <?php if ($visibleFrames === []): ?><div class="empty"><strong>No matching frames.</strong><span>Try another search or category.</span></div><?php else: ?><div class="masonry"><?php foreach ($visibleFrames as $index => $frame): ?><article class="frame <?= $index % 3 === 0 ? 'tall' : '' ?>"><button class="frame-image" type="button" data-title="<?= htmlspecialchars($frame['title'], ENT_QUOTES) ?>" data-story="<?= htmlspecialchars($frame['story'], ENT_QUOTES) ?>"><img src="assets/aistudio/<?= htmlspecialchars($frame['image'], ENT_QUOTES) ?>" alt="<?= htmlspecialchars($frame['title'], ENT_QUOTES) ?>"><span class="heart" aria-hidden="true">♡</span></button><div class="frame-meta"><div><h3><?= htmlspecialchars($frame['title']) ?></h3><p><?= htmlspecialchars($frame['story']) ?></p></div><span class="tag"><?= htmlspecialchars($frame['category']) ?></span></div></article><?php endforeach; ?></div><?php endif; ?>
        </section>

        <section class="poetry" id="poetry"><div><p class="eyebrow">DAILY LOVE VERSE</p><h2>For the light<br>you bring.</h2></div><blockquote>“Some people arrive<br>and make the whole world<br>feel softer.”</blockquote><span class="verse-date">22 · 12 · 2026 <b>✦</b></span></section>
        <section class="preview-note" id="studio"><span class="note-icon">✦</span><div><strong>This is a browser preview</strong><p>It mirrors the gallery with local sample data. Sign-in, Firestore, posting, chat, and viewer auditing remain in the Android app.</p></div></section>
    </main>
    <footer id="profile"><span>Made with love by Kenechukwu.</span><span>Mara edition · Preview build</span></footer>
</div>
<dialog id="frame-dialog"><button class="dialog-close" type="button" aria-label="Close">×</button><p class="eyebrow">FRAME STORY</p><h2 id="dialog-title"></h2><p id="dialog-story"></p></dialog>
<script>
document.querySelectorAll('.frame-image').forEach((button) => button.addEventListener('click', () => { document.querySelector('#dialog-title').textContent = button.dataset.title; document.querySelector('#dialog-story').textContent = button.dataset.story; document.querySelector('#frame-dialog').showModal(); }));
document.querySelector('.dialog-close').addEventListener('click', () => document.querySelector('#frame-dialog').close());
</script>
</body>
</html>
