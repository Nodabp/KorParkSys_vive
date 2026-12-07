-- Local screenshot fixture only. Application source and original seed remain unchanged.
-- Replace the non-working password placeholders with a disposable demo account.
UPDATE admin SET username = 'admin@example.test', password = 'baseline-demo-only' WHERE username = 'admin1';

-- Keep the original sample vehicles, using relative dates for repeatable demos.
UPDATE parking_log
SET in_time = DATE_ADD(in_time, INTERVAL DATEDIFF(CURDATE(), '2025-06-29') DAY),
    out_time = DATE_ADD(out_time, INTERVAL DATEDIFF(CURDATE(), '2025-06-29') DAY);
UPDATE parking_log SET in_time = DATE_SUB(NOW(), INTERVAL (30 + id * 17) MINUTE)
WHERE out_time IS NULL;
UPDATE monthly_member SET start_date = DATE_SUB(CURDATE(), INTERVAL 7 DAY),
                          end_date = DATE_ADD(CURDATE(), INTERVAL 23 DAY);

-- Reconcile occupied flags with active logs in the supplied seed.
UPDATE parking_spot ps SET is_occupied = EXISTS (
    SELECT 1 FROM parking_log pl WHERE pl.parking_spot = ps.spot_number AND pl.out_time IS NULL
);
