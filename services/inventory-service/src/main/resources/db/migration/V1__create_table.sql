-- Create inventory_items table
CREATE TABLE inventory_items
(
    id                 BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    isbn               VARCHAR(20) NOT NULL UNIQUE,
    total_quantity     INTEGER     NOT NULL DEFAULT 0,
    available_quantity INTEGER     NOT NULL DEFAULT 0,
    sold_quantity      INTEGER     NOT NULL DEFAULT 0,
    damaged_quantity   INTEGER     NOT NULL DEFAULT 0,
    created_at         TIMESTAMP WITH TIME ZONE,
    updated_at         TIMESTAMP WITH TIME ZONE
);

-- Create book_copies table
CREATE TABLE book_copies
(
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    isbn        VARCHAR(20) NOT NULL REFERENCES inventory_items (isbn),
    copy_id     VARCHAR(20) NOT NULL UNIQUE,
    barcode     VARCHAR(50) UNIQUE,
    location    VARCHAR(50),
    status      VARCHAR(20) NOT NULL     DEFAULT 'AVAILABLE',
    acquired_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT valid_status CHECK (status IN ('AVAILABLE', 'SOLD', 'DAMAGED', 'LOST'))
);

-- Create rental_records table
CREATE TABLE rental_records
(
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    isbn        VARCHAR(20) NOT NULL REFERENCES inventory_items (isbn),
    copy_id     VARCHAR(20) REFERENCES book_copies (copy_id),
    user_id     VARCHAR(50) NOT NULL,
    action      VARCHAR(20) NOT NULL,
    quantity    INTEGER     NOT NULL,
    action_date TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    note        TEXT,
    CONSTRAINT valid_action CHECK (action IN ('IMPORT', 'SELL', 'DAMAGED', 'LOST', 'INIT', 'DELETE')
)
    );

-- Create indexes for performance
-- CREATE INDEX idx_inventory_items_isbn ON inventory_items (isbn);
-- CREATE INDEX idx_book_copies_isbn ON book_copies (isbn);
-- CREATE INDEX idx_book_copies_status ON book_copies (status);
-- CREATE INDEX idx_rental_records_isbn ON rental_records (isbn);
-- CREATE INDEX idx_rental_records_copy_id ON rental_records (copy_id);