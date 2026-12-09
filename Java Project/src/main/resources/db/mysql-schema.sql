-- ============================================================================
-- Verdant Online Art Exhibition Platform - MySQL / MariaDB Reference Schema
-- ============================================================================
-- Recommended setup (run as a privileged MySQL/MariaDB admin user):
--
--   CREATE DATABASE IF NOT EXISTS artexhibition
--     CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
--   CREATE USER IF NOT EXISTS 'artexhibition_user'@'localhost'
--     IDENTIFIED BY 'your_strong_password';
--   GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX, REFERENCES
--     ON artexhibition.* TO 'artexhibition_user'@'localhost';
--   FLUSH PRIVILEGES;
-- ============================================================================

CREATE DATABASE IF NOT EXISTS artexhibition
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE artexhibition;

CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL,
    bio LONGTEXT,
    avatar_url LONGTEXT,
    location VARCHAR(255),
    website VARCHAR(255),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6),
    INDEX idx_users_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    slug VARCHAR(255),
    description VARCHAR(1000),
    display_order INT NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS artworks (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description LONGTEXT,
    image_url LONGTEXT NOT NULL,
    thumbnail_url LONGTEXT,
    artist_id BIGINT NOT NULL,
    owner_id BIGINT NOT NULL,
    category_id BIGINT,
    medium VARCHAR(255),
    dimensions VARCHAR(255),
    year_created INT,
    original_price DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    discount_percent DECIMAL(5, 2) DEFAULT 0.00,
    final_price DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    status VARCHAR(50) NOT NULL,
    for_sale BOOLEAN NOT NULL DEFAULT TRUE,
    moderation_comment VARCHAR(1000),
    views_count BIGINT NOT NULL DEFAULT 0,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6),
    CONSTRAINT fk_artworks_artist FOREIGN KEY (artist_id) REFERENCES users(id),
    CONSTRAINT fk_artworks_owner FOREIGN KEY (owner_id) REFERENCES users(id),
    CONSTRAINT fk_artworks_category FOREIGN KEY (category_id) REFERENCES categories(id),
    INDEX idx_artworks_status_sale (status, for_sale),
    INDEX idx_artworks_category (category_id),
    INDEX idx_artworks_artist (artist_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS exhibitions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description LONGTEXT,
    curator_statement LONGTEXT,
    cover_image_url LONGTEXT NOT NULL,
    start_date DATETIME(6) NOT NULL,
    end_date DATETIME(6) NOT NULL,
    status VARCHAR(50) NOT NULL,
    location_type VARCHAR(255),
    created_at DATETIME(6) NOT NULL,
    INDEX idx_exhibitions_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS exhibition_artworks (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    exhibition_id BIGINT NOT NULL,
    artwork_id BIGINT NOT NULL,
    submitted_by_id BIGINT NOT NULL,
    status VARCHAR(50) NOT NULL,
    curator_notes VARCHAR(1000),
    submission_date DATETIME(6) NOT NULL,
    CONSTRAINT uk_exhibition_artwork UNIQUE (exhibition_id, artwork_id),
    CONSTRAINT fk_ea_exhibition FOREIGN KEY (exhibition_id) REFERENCES exhibitions(id),
    CONSTRAINT fk_ea_artwork FOREIGN KEY (artwork_id) REFERENCES artworks(id),
    CONSTRAINT fk_ea_user FOREIGN KEY (submitted_by_id) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS auctions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description VARCHAR(2000),
    artwork_id BIGINT NOT NULL,
    seller_id BIGINT NOT NULL,
    starting_price DECIMAL(12, 2) NOT NULL,
    reserve_price DECIMAL(12, 2),
    min_bid_increment DECIMAL(12, 2) NOT NULL DEFAULT 25.00,
    current_highest_bid DECIMAL(12, 2),
    highest_bidder_id BIGINT,
    bid_count INT NOT NULL DEFAULT 0,
    start_time DATETIME(6) NOT NULL,
    end_time DATETIME(6) NOT NULL,
    status VARCHAR(50) NOT NULL,
    settled BOOLEAN NOT NULL DEFAULT FALSE,
    settled_at DATETIME(6),
    created_at DATETIME(6) NOT NULL,
    CONSTRAINT fk_auctions_artwork FOREIGN KEY (artwork_id) REFERENCES artworks(id),
    CONSTRAINT fk_auctions_seller FOREIGN KEY (seller_id) REFERENCES users(id),
    CONSTRAINT fk_auctions_bidder FOREIGN KEY (highest_bidder_id) REFERENCES users(id),
    INDEX idx_auctions_status_end (status, end_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS bids (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    auction_id BIGINT NOT NULL,
    bidder_id BIGINT NOT NULL,
    amount DECIMAL(12, 2) NOT NULL,
    bid_time DATETIME(6) NOT NULL,
    winning BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_bids_auction FOREIGN KEY (auction_id) REFERENCES auctions(id),
    CONSTRAINT fk_bids_bidder FOREIGN KEY (bidder_id) REFERENCES users(id),
    INDEX idx_bids_auction_time (auction_id, bid_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS purchases (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_number VARCHAR(255) NOT NULL UNIQUE,
    artwork_id BIGINT NOT NULL,
    buyer_id BIGINT NOT NULL,
    seller_id BIGINT NOT NULL,
    price_paid DECIMAL(12, 2) NOT NULL,
    platform_fee DECIMAL(12, 2) NOT NULL,
    seller_payout DECIMAL(12, 2) NOT NULL,
    purchase_type VARCHAR(50) NOT NULL,
    payment_status VARCHAR(50) NOT NULL,
    payment_reference VARCHAR(255),
    purchase_date DATETIME(6) NOT NULL,
    billing_name VARCHAR(255),
    billing_email VARCHAR(255),
    CONSTRAINT fk_purchases_artwork FOREIGN KEY (artwork_id) REFERENCES artworks(id),
    CONSTRAINT fk_purchases_buyer FOREIGN KEY (buyer_id) REFERENCES users(id),
    CONSTRAINT fk_purchases_seller FOREIGN KEY (seller_id) REFERENCES users(id),
    INDEX idx_purchases_date (purchase_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS conversations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    artwork_id BIGINT,
    user1_id BIGINT NOT NULL,
    user2_id BIGINT NOT NULL,
    last_message_at DATETIME(6) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    CONSTRAINT fk_conv_artwork FOREIGN KEY (artwork_id) REFERENCES artworks(id),
    CONSTRAINT fk_conv_user1 FOREIGN KEY (user1_id) REFERENCES users(id),
    CONSTRAINT fk_conv_user2 FOREIGN KEY (user2_id) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS negotiation_offers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    conversation_id BIGINT NOT NULL,
    artwork_id BIGINT NOT NULL,
    offered_by_id BIGINT NOT NULL,
    offered_to_id BIGINT NOT NULL,
    offer_amount DECIMAL(12, 2) NOT NULL,
    status VARCHAR(50) NOT NULL,
    note VARCHAR(1000),
    created_at DATETIME(6) NOT NULL,
    responded_at DATETIME(6),
    CONSTRAINT fk_offer_conv FOREIGN KEY (conversation_id) REFERENCES conversations(id),
    CONSTRAINT fk_offer_artwork FOREIGN KEY (artwork_id) REFERENCES artworks(id),
    CONSTRAINT fk_offer_by FOREIGN KEY (offered_by_id) REFERENCES users(id),
    CONSTRAINT fk_offer_to FOREIGN KEY (offered_to_id) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS messages (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    conversation_id BIGINT NOT NULL,
    sender_id BIGINT NOT NULL,
    content LONGTEXT NOT NULL,
    sent_at DATETIME(6) NOT NULL,
    read_status BOOLEAN NOT NULL DEFAULT FALSE,
    offer_id BIGINT,
    CONSTRAINT fk_msg_conv FOREIGN KEY (conversation_id) REFERENCES conversations(id),
    CONSTRAINT fk_msg_sender FOREIGN KEY (sender_id) REFERENCES users(id),
    CONSTRAINT fk_msg_offer FOREIGN KEY (offer_id) REFERENCES negotiation_offers(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT,
    target_role VARCHAR(50),
    title VARCHAR(255) NOT NULL,
    message VARCHAR(2000) NOT NULL,
    link VARCHAR(255),
    read_status BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME(6) NOT NULL,
    CONSTRAINT fk_notif_user FOREIGN KEY (user_id) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS wishlists (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    artwork_id BIGINT NOT NULL,
    added_at DATETIME(6) NOT NULL,
    CONSTRAINT uk_wishlist_user_artwork UNIQUE (user_id, artwork_id),
    CONSTRAINT fk_wishlist_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_wishlist_artwork FOREIGN KEY (artwork_id) REFERENCES artworks(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS system_settings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    setting_key VARCHAR(255) NOT NULL UNIQUE,
    setting_value VARCHAR(2000) NOT NULL,
    description VARCHAR(255)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
