<?php
declare(strict_types=1);
require __DIR__ . '/lib.php';
db();
header('Content-Type: application/json; charset=utf-8');
echo json_encode(['ok' => true, 'service' => 'kenechukwu-mara']);
