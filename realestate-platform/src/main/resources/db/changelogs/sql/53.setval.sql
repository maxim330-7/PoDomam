SELECT setval('users_user_id_seq',           (SELECT MAX(user_id)        FROM users));
SELECT setval('buildings_building_id_seq',   (SELECT MAX(building_id)    FROM buildings));
SELECT setval('listings_listing_id_seq',     (SELECT MAX(listing_id)     FROM listings));
SELECT setval('listing_images_image_id_seq', (SELECT MAX(image_id)       FROM listing_images));