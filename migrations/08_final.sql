ALTER TABLE pools ALTER COLUMN status TYPE varchar(12);
ALTER TABLE requests ALTER COLUMN status TYPE varchar(12);

UPDATE pools SET status = (
    CASE
        WHEN status = '0' THEN 'AVAILABLE'
        WHEN status = '1' THEN 'DELIVERING'
        WHEN status = '2' THEN 'PAUSED'
        WHEN status = '3' THEN 'CANCELLED'
        WHEN status = '4' THEN 'FINISHED'
    END
);

UPDATE requests SET status = (
    CASE
        WHEN status = '0' THEN 'PENDING'
        WHEN status = '1' THEN 'ACCEPTED'
        WHEN status = '2' THEN 'REJECTED'
        WHEN status = '3' THEN 'DELIVERED'
    END
);

INSERT INTO migrations (id) VALUES (8);