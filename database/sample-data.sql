-- =============================================================================
-- ParkEase India (Telangana) Sample Data Script
-- Note: Sample passwords below use standard BCrypt hashes:
--   admin@parkease.in -> Admin@123
--   arjun@parkease.in -> User@123
--   priya@parkease.in -> User@123
-- =============================================================================

USE parkease_db;

-- Seed Users (Admin + Demo Drivers)
INSERT INTO users (name, email, phone, password, role, created_at)
SELECT 'ParkEase Admin', 'admin@parkease.in', '+91-98490-00100',
       '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ADMIN', CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'admin@parkease.in');

INSERT INTO users (name, email, phone, password, role, created_at)
SELECT 'Arjun Reddy', 'arjun@parkease.in', '+91-98490-11223',
       '$2a$10$7EqJtq98hPqEX7fNZaFWoO5rN9J5wZ2fM4V3G8M4rJ4p9gX5l6W9a', 'USER', CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'arjun@parkease.in');

INSERT INTO users (name, email, phone, password, role, created_at)
SELECT 'Priya Sharma', 'priya@parkease.in', '+91-98490-44556',
       '$2a$10$7EqJtq98hPqEX7fNZaFWoO5rN9J5wZ2fM4V3G8M4rJ4p9gX5l6W9a', 'USER', CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'priya@parkease.in');

-- Seed Telangana Parking Locations (INR per hour)
-- Hyderabad District
INSERT INTO parking_locations (location_name, country, state, district, city, area, landmark, pincode, address, total_slots, price_per_hour, description, created_at)
SELECT 'Cyber Towers Smart Parking', 'India', 'Telangana', 'Hyderabad', 'Hyderabad', 'Hitech City', 'Near Cyber Towers Junction', '500081',
       'Plot 14, HITEC City Main Road, Hitech City, Hyderabad, Telangana 500081', 10, 50.00,
       '[DEMO] 24/7 covered multi-level IT corridor parking with EV fast chargers and FASTag entry.', CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM parking_locations WHERE location_name = 'Cyber Towers Smart Parking');

INSERT INTO parking_locations (location_name, country, state, district, city, area, landmark, pincode, address, total_slots, price_per_hour, description, created_at)
SELECT 'Madhapur Metro Plaza Parking', 'India', 'Telangana', 'Hyderabad', 'Hyderabad', 'Madhapur', 'Opposite Madhapur Metro Station', '500081',
       '100 Feet Road, Madhapur, Hyderabad, Telangana 500081', 8, 40.00,
       '[DEMO] Shaded commuter and retail parking steps away from Madhapur Metro and Image Hospital.', CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM parking_locations WHERE location_name = 'Madhapur Metro Plaza Parking');

INSERT INTO parking_locations (location_name, country, state, district, city, area, landmark, pincode, address, total_slots, price_per_hour, description, created_at)
SELECT 'Gachibowli Financial Hub Deck', 'India', 'Telangana', 'Hyderabad', 'Hyderabad', 'Gachibowli', 'Near ORR Financial District Exit', '500032',
       'ISB Road, Financial District, Gachibowli, Hyderabad, Telangana 500032', 8, 50.00,
       '[DEMO] High-security smart bay deck serving IT campuses, hotels, and ORR commuters.', CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM parking_locations WHERE location_name = 'Gachibowli Financial Hub Deck');

INSERT INTO parking_locations (location_name, country, state, district, city, area, landmark, pincode, address, total_slots, price_per_hour, description, created_at)
SELECT 'Ameerpet Metro Multi-Level Parking', 'India', 'Telangana', 'Hyderabad', 'Hyderabad', 'Ameerpet', 'Adjacent to Ameerpet Interchange Metro', '500038',
       'Satyam Theatre Road, Ameerpet, Hyderabad, Telangana 500038', 8, 30.00,
       '[DEMO] Central interchange parking ideal for daily metro commuters and coaching hub visitors.', CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM parking_locations WHERE location_name = 'Ameerpet Metro Multi-Level Parking');

INSERT INTO parking_locations (location_name, country, state, district, city, area, landmark, pincode, address, total_slots, price_per_hour, description, created_at)
SELECT 'Kukatpally KPHB Forum Parking', 'India', 'Telangana', 'Hyderabad', 'Hyderabad', 'Kukatpally', 'Near KPHB Metro & Nexus Mall', '500072',
       'KPHB Colony Main Road, Kukatpally, Hyderabad, Telangana 500072', 8, 40.00,
       '[DEMO] Spacious family parking with SUV bays, CCTV monitoring, and direct mall access.', CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM parking_locations WHERE location_name = 'Kukatpally KPHB Forum Parking');

-- Warangal District
INSERT INTO parking_locations (location_name, country, state, district, city, area, landmark, pincode, address, total_slots, price_per_hour, description, created_at)
SELECT 'Hanamkonda Chowrasta Smart Deck', 'India', 'Telangana', 'Warangal', 'Warangal', 'Hanamkonda', 'Near Thousand Pillar Temple', '506001',
       'Nakkalagutta Main Road, Hanamkonda, Warangal, Telangana 506001', 8, 25.00,
       '[DEMO] Convenient covered parking near Hanamkonda commercial center and heritage zone.', CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM parking_locations WHERE location_name = 'Hanamkonda Chowrasta Smart Deck');

INSERT INTO parking_locations (location_name, country, state, district, city, area, landmark, pincode, address, total_slots, price_per_hour, description, created_at)
SELECT 'Kazipet Railway Junction Parking', 'India', 'Telangana', 'Warangal', 'Warangal', 'Kazipet', 'Opposite Kazipet Junction Main Gate', '506003',
       'Station Road, Kazipet, Warangal, Telangana 506003', 6, 20.00,
       '[DEMO] 24-hour railway commuter parking with short-stay and full-day bay reservations.', CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM parking_locations WHERE location_name = 'Kazipet Railway Junction Parking');

-- Karimnagar District
INSERT INTO parking_locations (location_name, country, state, district, city, area, landmark, pincode, address, total_slots, price_per_hour, description, created_at)
SELECT 'Karimnagar Tower Circle Plaza', 'India', 'Telangana', 'Karimnagar', 'Karimnagar', 'Karimnagar town', 'Near Tower Circle & Collectorate', '505001',
       'Prakasham Gunj Road, Karimnagar town, Karimnagar, Telangana 505001', 6, 20.00,
       '[DEMO] Central town parking close to Tower Circle markets, banks, and district offices.', CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM parking_locations WHERE location_name = 'Karimnagar Tower Circle Plaza');

-- Khammam District
INSERT INTO parking_locations (location_name, country, state, district, city, area, landmark, pincode, address, total_slots, price_per_hour, description, created_at)
SELECT 'Khammam Bus Stand Smart Lot', 'India', 'Telangana', 'Khammam', 'Khammam', 'Khammam town', 'Opposite TSRTC Bus Stand & Wyra Road', '507001',
       'Wyra Road, Khammam town, Khammam, Telangana 507001', 6, 20.00,
       '[DEMO] Organized town-center parking serving Wyra Road shoppers and bus commuters.', CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM parking_locations WHERE location_name = 'Khammam Bus Stand Smart Lot');

-- Nizamabad District
INSERT INTO parking_locations (location_name, country, state, district, city, area, landmark, pincode, address, total_slots, price_per_hour, description, created_at)
SELECT 'Nizamabad Station Road Hub', 'India', 'Telangana', 'Nizamabad', 'Nizamabad', 'Nizamabad town', 'Near Nizamabad Railway Station', '503001',
       'Station Road, Subhash Nagar, Nizamabad town, Nizamabad, Telangana 503001', 6, 20.00,
       '[DEMO] Safe 24/7 parking near Nizamabad Railway Station and Clock Tower market.', CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM parking_locations WHERE location_name = 'Nizamabad Station Road Hub');

-- Mark previously seeded records as demo data when this script is rerun.
UPDATE parking_locations
SET description = CONCAT('[DEMO] ', COALESCE(description, ''))
WHERE location_name IN (
    'Cyber Towers Smart Parking',
    'Madhapur Metro Plaza Parking',
    'Gachibowli Financial Hub Deck',
    'Ameerpet Metro Multi-Level Parking',
    'Kukatpally KPHB Forum Parking',
    'Hanamkonda Chowrasta Smart Deck',
    'Kazipet Railway Junction Parking',
    'Karimnagar Tower Circle Plaza',
    'Khammam Bus Stand Smart Lot',
    'Nizamabad Station Road Hub'
)
  AND (description IS NULL OR LEFT(description, 6) <> '[DEMO]');

-- Seed Parking Slots for each Telangana location
INSERT INTO parking_slots (location_id, slot_number, slot_type, status)
SELECT l.location_id, s.slot_number, s.slot_type, s.status
FROM parking_locations l
JOIN (
    SELECT 'H1' AS slot_number, 'STANDARD' AS slot_type, 'AVAILABLE' AS status UNION ALL
    SELECT 'H2', 'STANDARD', 'AVAILABLE' UNION ALL
    SELECT 'H3', 'COMPACT', 'OCCUPIED' UNION ALL
    SELECT 'H4', 'EV_CHARGING', 'AVAILABLE' UNION ALL
    SELECT 'H5', 'EV_CHARGING', 'RESERVED' UNION ALL
    SELECT 'H6', 'SUV', 'AVAILABLE' UNION ALL
    SELECT 'H7', 'STANDARD', 'AVAILABLE' UNION ALL
    SELECT 'H8', 'STANDARD', 'OCCUPIED' UNION ALL
    SELECT 'H9', 'HANDICAP', 'AVAILABLE' UNION ALL
    SELECT 'H10', 'SUV', 'AVAILABLE'
) s
WHERE l.location_name = 'Cyber Towers Smart Parking'
  AND NOT EXISTS (
      SELECT 1 FROM parking_slots ps WHERE ps.location_id = l.location_id AND ps.slot_number = s.slot_number
  );

INSERT INTO parking_slots (location_id, slot_number, slot_type, status)
SELECT l.location_id, s.slot_number, s.slot_type, s.status
FROM parking_locations l
JOIN (
    SELECT 'M1' AS slot_number, 'STANDARD' AS slot_type, 'AVAILABLE' AS status UNION ALL
    SELECT 'M2', 'COMPACT', 'AVAILABLE' UNION ALL
    SELECT 'M3', 'EV_CHARGING', 'AVAILABLE' UNION ALL
    SELECT 'M4', 'STANDARD', 'OCCUPIED' UNION ALL
    SELECT 'M5', 'SUV', 'RESERVED' UNION ALL
    SELECT 'M6', 'STANDARD', 'AVAILABLE' UNION ALL
    SELECT 'M7', 'HANDICAP', 'AVAILABLE' UNION ALL
    SELECT 'M8', 'COMPACT', 'AVAILABLE'
) s
WHERE l.location_name IN ('Madhapur Metro Plaza Parking', 'Gachibowli Financial Hub Deck', 'Ameerpet Metro Multi-Level Parking', 'Kukatpally KPHB Forum Parking', 'Hanamkonda Chowrasta Smart Deck')
  AND NOT EXISTS (
      SELECT 1 FROM parking_slots ps WHERE ps.location_id = l.location_id AND ps.slot_number = s.slot_number
  );

INSERT INTO parking_slots (location_id, slot_number, slot_type, status)
SELECT l.location_id, s.slot_number, s.slot_type, s.status
FROM parking_locations l
JOIN (
    SELECT 'T1' AS slot_number, 'STANDARD' AS slot_type, 'AVAILABLE' AS status UNION ALL
    SELECT 'T2', 'COMPACT', 'AVAILABLE' UNION ALL
    SELECT 'T3', 'STANDARD', 'OCCUPIED' UNION ALL
    SELECT 'T4', 'SUV', 'AVAILABLE' UNION ALL
    SELECT 'T5', 'EV_CHARGING', 'AVAILABLE' UNION ALL
    SELECT 'T6', 'HANDICAP', 'AVAILABLE'
) s
WHERE l.location_name IN ('Kazipet Railway Junction Parking', 'Karimnagar Tower Circle Plaza', 'Khammam Bus Stand Smart Lot', 'Nizamabad Station Road Hub')
  AND NOT EXISTS (
      SELECT 1 FROM parking_slots ps WHERE ps.location_id = l.location_id AND ps.slot_number = s.slot_number
  );
