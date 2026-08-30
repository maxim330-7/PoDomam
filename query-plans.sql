SELECT * FROM users u
INNER JOIN role_type rt ON u.role_id = rt.role_id;

SELECT * FROM user_moderation_log l
INNER JOIN users target ON l.target_user = target.user_id
INNER JOIN users performer ON l.performed_by = performer.user_id
INNER JOIN user_event_type et ON l.event_type_id = et.event_type_id;

SELECT * FROM business_profiles bp
INNER JOIN users owner ON bp.user_id = owner.user_id
LEFT JOIN users verifier ON bp.verified_by = verifier.user_id;

SELECT * FROM listings l
INNER JOIN users seller ON l.seller_id = seller.user_id
INNER JOIN buildings b ON l.building_id = b.building_id
INNER JOIN property_type pt ON l.property_type_id = pt.property_type_id
INNER JOIN listing_status_type st ON l.status_id = st.status_id
LEFT JOIN users deleter ON l.deleted_by = deleter.user_id;

SELECT * FROM listing_status_history h
LEFT JOIN users u ON h.updated_by = u.user_id
LEFT JOIN listings l ON h.listing_id = l.listing_id
INNER JOIN listing_status_type old_st ON h.old_status_id = old_st.status_id
INNER JOIN listing_status_type new_st ON h.new_status_id = new_st.status_id;

SELECT * FROM listing_images li
INNER JOIN listings l ON li.listing_id = l.listing_id;

SELECT * FROM listing_stats ls
INNER JOIN listings l ON ls.listing_id = l.listing_id;

SELECT * FROM dialogs d
LEFT JOIN listings l ON d.listing_id = l.listing_id
INNER JOIN users buyer ON d.buyer_id = buyer.user_id
LEFT JOIN users admin ON d.assigned_admin_id = admin.user_id;

SELECT * FROM messages m
INNER JOIN dialogs d ON m.dialog_id = d.dialog_id
INNER JOIN users sender ON m.sender_id = sender.user_id;

SELECT * FROM favorites f
INNER JOIN listings l ON f.listing_id = l.listing_id
INNER JOIN users u ON f.user_id = u.user_id;

SELECT * FROM blocking_users bu
INNER JOIN users blocker ON bu.user_id = blocker.user_id
INNER JOIN users blocked ON bu.user_block_id = blocked.user_id;

-- Запросы с WHERE по FK-полю — для демонстрации Index Scan

SELECT * FROM users u
INNER JOIN role_type rt ON u.role_id = rt.role_id
WHERE u.user_id = 42;

SELECT * FROM user_moderation_log l
INNER JOIN users target ON l.target_user = target.user_id
INNER JOIN users performer ON l.performed_by = performer.user_id
INNER JOIN user_event_type et ON l.event_type_id = et.event_type_id
WHERE l.target_user = 42;

SELECT * FROM business_profiles bp
INNER JOIN users owner ON bp.user_id = owner.user_id
LEFT JOIN users verifier ON bp.verified_by = verifier.user_id
WHERE bp.user_id = 40; 

SELECT * FROM listings l
INNER JOIN users seller ON l.seller_id = seller.user_id
INNER JOIN buildings b ON l.building_id = b.building_id
INNER JOIN property_type pt ON l.property_type_id = pt.property_type_id
INNER JOIN listing_status_type st ON l.status_id = st.status_id
LEFT JOIN users deleter ON l.deleted_by = deleter.user_id
WHERE l.seller_id = 42;

SELECT * FROM listing_status_history h
LEFT JOIN users u ON h.updated_by = u.user_id
LEFT JOIN listings l ON h.listing_id = l.listing_id
INNER JOIN listing_status_type old_st ON h.old_status_id = old_st.status_id
INNER JOIN listing_status_type new_st ON h.new_status_id = new_st.status_id
WHERE h.listing_id = 42;

SELECT * FROM listing_images li
INNER JOIN listings l ON li.listing_id = l.listing_id
WHERE li.listing_id = 42;

SELECT * FROM listing_stats ls
INNER JOIN listings l ON ls.listing_id = l.listing_id
WHERE ls.listing_id = 42;

SELECT * FROM dialogs d
LEFT JOIN listings l ON d.listing_id = l.listing_id
INNER JOIN users buyer ON d.buyer_id = buyer.user_id
LEFT JOIN users admin ON d.assigned_admin_id = admin.user_id
WHERE d.buyer_id = 42;

SELECT * FROM messages m
INNER JOIN dialogs d ON m.dialog_id = d.dialog_id
INNER JOIN users sender ON m.sender_id = sender.user_id
WHERE m.dialog_id = 42;

SELECT * FROM favorites f
INNER JOIN listings l ON f.listing_id = l.listing_id
INNER JOIN users u ON f.user_id = u.user_id
WHERE f.user_id = 42;

SELECT * FROM blocking_users bu
INNER JOIN users blocker ON bu.user_id = blocker.user_id
INNER JOIN users blocked ON bu.user_block_id = blocked.user_id
WHERE bu.user_id = 42;