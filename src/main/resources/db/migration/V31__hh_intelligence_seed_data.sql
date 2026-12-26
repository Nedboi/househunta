-- ============================================================
-- V31 — HouseHunta Intelligence: Seed Data
-- Default AI providers, versioned prompts, sample acquisition source
-- ============================================================

INSERT IGNORE INTO hh_ai_providers (name, provider_type, api_endpoint, model_name, is_active, priority, config_json) VALUES
('OpenAI', 'OPENAI', 'https://api.openai.com/v1/chat/completions', 'gpt-4o-mini', TRUE, 1, '{}'),
('Anthropic', 'ANTHROPIC', 'https://api.anthropic.com/v1/messages', 'claude-3-5-sonnet-20241022', FALSE, 2, '{}');

INSERT IGNORE INTO hh_ai_prompts (worker_name, version, system_prompt, user_prompt_template, output_schema_json, is_active) VALUES
('message_classification', '1.0.0',
 'You are an AI classifier for real estate WhatsApp messages in Nigeria. Classify each message as one of: RENTAL, SALE, SHORTLET, COMMERCIAL, LAND, DEVELOPMENT, PROPERTY_MANAGEMENT, DUPLICATE, or NON_PROPERTY. Set isPropertyAd=true for any property advertisement. Return JSON only.',
 'Classify this WhatsApp message as a property advertisement type. Return JSON with fields: messageType (enum), isPropertyAd (boolean), confidence (0-100), reason (string), flags (list of strings).\n\nMessage: {{message_text}}\nSource Group: {{source_group}}',
 '{"type":"object","properties":{"messageType":{"type":"string"},"isPropertyAd":{"type":"boolean"},"confidence":{"type":"number"},"reason":{"type":"string"},"flags":{"type":"array"}},"required":["messageType","isPropertyAd","confidence","reason"]}',
 TRUE),
('property_extraction', '1.0.0',
 'You are a property listing extraction AI. Extract structured property data from Nigerian real estate WhatsApp ads. Parse informal terms: "4.5m yearly" = price 4500000, rental period yearly. "BQ" = boys quarter. "250m" likely means ₦250 million for sale. Handle Nigerian currency (₦ or NGN). Return JSON only with the exact schema provided. Use null for unknown fields. Include a confidence score per field.',
 'Extract property listing data from this WhatsApp advertisement. Parse Nigerian real estate terminology. The sender''s WhatsApp number is {{sender_phone}}. Return JSON matching this schema:\n{\n  "overallConfidence": 85.5,\n  "property": {"title": "string", "propertyType": "string", "transactionType": "string", "bedrooms": 2, "bathrooms": 2.0, "toilets": 2, "livingRooms": 1, "floors": 1, "furnishingStatus": "string", "parking": true, "propertyCondition": "string", "facilities": ["string"], "securityFeatures": ["string"]},\n  "location": {"state": "string", "city": "string", "localGovernmentArea": "string", "neighbourhood": "string", "estate": "string", "street": "string", "nearbyLandmarks": "string", "latitude": null, "longitude": null},\n  "financial": {"price": 4500000, "currency": "NGN", "rentalPeriod": "yearly", "agencyFee": null, "legalFee": null, "cautionFee": null, "serviceCharge": null, "paymentConditions": "string", "negotiable": true},\n  "agent": {"phone": "{{sender_phone}}", "name": "string", "company": "string", "sourceGroup": "{{source_group}}"},\n  "media": {"imageUrls": ["string"], "imageDescriptions": ["string"]},\n  "rawText": "{{message_text}}"\n}\n\nMessage text: {{message_text}}',
 '{"type":"object","properties":{"overallConfidence":{"type":"number"},"property":{"type":"object"},"location":{"type":"object"},"financial":{"type":"object"},"agent":{"type":"object"},"media":{"type":"object"},"rawText":{"type":"string"}},"required":["overallConfidence","property","location","financial"]}',
 TRUE);

INSERT IGNORE INTO hh_ai_sources (source_name, source_type, whatsapp_number, group_identifier, display_name, is_active, config_json) VALUES
('WhatsApp - Lagos Property Groups', 'WHATSAPP_GROUP', NULL, '+2348012345678-lagos-properties', 'Lagos Property Hub', TRUE, '{}');

INSERT IGNORE INTO hh_ai_settings (setting_key, setting_value, description, category) VALUES
('whatsapp_webhook_secret', SHA2(CONCAT(RAND(), NOW()), 256), 'Secret for verifying WhatsApp webhook payloads', 'whatsapp'),
('hhi_sitemap_enabled', 'true', 'Enable HHI sitemap generation', 'seo'),
('hhi_location_pages_min_properties', '5', 'Min properties for location landing page', 'seo'),
('hhi_daily_post_limit', '10', 'Max social posts per day', 'social');
