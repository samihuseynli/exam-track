-- ==============================
-- USERS
-- ==============================
INSERT INTO "user" (password, username, role, i_caluuid) VALUES
															 ('$argon2id$v=19$m=16384,t=2,p=1$hv9iJTnof19YFAp83Psnpg$kyme0dDZYq/HT7bXxFW/JxsZIan2aXsymPiZRey6yZM', 'vagner', 2, NULL),
															 ('$argon2id$v=19$m=16384,t=2,p=1$uFv/i6h5VboQKkb7ELxz8A$XHC/7ThkuLEFubTVISHrXiuFelibbS9k2F/js5CTSWU', 'adminn', 1, NULL),
															 ('$argon2id$v=19$m=16384,t=2,p=1$87Sw5rWZIEAZ87ga6zJfPA$s884yJANICk4nq5RHzupo8FHuckZHl1qNUe2AaCoE04', 'singhana', 0, NULL),
															 ('$argon2id$v=19$m=16384,t=2,p=1$hKNlHA3gCPfQJQqEVc1VVg$wf5iZdoi2h8Noyd1pqoQMfzAuzQpJ65G0JQi53RpwjQ', 'tarasdar', 0, NULL),
															 ('$argon2id$v=19$m=16384,t=2,p=1$rTW+r899QPz93rpHtt3XjQ$8YvEVt6v76xQXSegPibID2WHILziOD4erdqdGE1gjVY', 'chashdmy', 0, NULL),
															 ('$argon2id$v=19$m=16384,t=2,p=1$5MH8wTZjNoNLwl7oHSl68A$LIv9RS3f05sxu06t8znAyAZPLgH3xLQLDoBv43oAb/A', 'jaburjak', 2, NULL),
															 ('$argon2id$v=19$m=16384,t=2,p=1$2yedDs2LBWmjHe8gNFkv1g$JQlNHLvYii+OGtwamnPbf3+xt3j6ONWRltop16xyveQ', 'avetinar', 0, NULL),
															 ('$argon2id$v=19$m=16384,t=2,p=1$cDIGhmkGKoLSBejuQnlE3w$gGypsaX46PueqVggGjHwaCmBRO0v/QKXQqGyXs9nlnw', 'azarosof', 0, NULL),
															 ('$argon2id$v=19$m=16384,t=2,p=1$BLdLE/QutnzYlu0YQR8Etg$KukLmEwzs6RUP8fx0mdXm+riNExIVF7iyIuyNTIu/vA','shevcpav',2,NULL);

-- ==============================
-- INSTITUTION
-- ==============================
INSERT INTO institution (description, name, owner_id) VALUES
														  ('Czech Technical University in Prague', 'CVUT',
														   (SELECT id FROM "user" WHERE username='vagner')),
														  ('Ukrainian university in chernivetsʹka oblast', 'CNU',
														   (SELECT id FROM "user" WHERE username='adminn')),
														  ('Huh?', 'CTU2',
														   (SELECT id FROM "user" WHERE username='jaburjak'));

-- ==============================
-- INSTITUTION_USER
-- ==============================
INSERT INTO institution_user (institution_id, members_id) VALUES
															  (
																  (SELECT id FROM institution WHERE name='CVUT'),
																  (SELECT id FROM "user" WHERE username='vagner')
															  ),
															  (
																  (SELECT id FROM institution WHERE name='CVUT'),
																  (SELECT id FROM "user" WHERE username='jaburjak')
															  ),
															  (
																  (SELECT id FROM institution WHERE name='CNU'),
																  (SELECT id FROM "user" WHERE username='adminn')
															  ),
															  (
																  (SELECT id FROM institution WHERE name='CTU2'),
																  (SELECT id FROM "user" WHERE username='jaburjak')
															  );

-- ==============================
-- COURSE
-- ==============================
INSERT INTO course (abbreviation, name, owner_id) VALUES
													  ('BIE-PA1', 'Programming and algorithmic 1',
													   (SELECT id FROM "user" WHERE username='jaburjak')),
													  ('HDGH', 'How did we get here?',
													   (SELECT id FROM "user" WHERE username='jaburjak'));

-- ==============================
-- COURSE_TEMPLATE
-- ==============================
INSERT INTO course_template (abbreviation, name, institution_id, owner_id) VALUES
																			   ('BIE-PA1', 'Programming and algorithmic 1',
																				(SELECT id FROM institution WHERE name='CVUT'),
																				(SELECT id FROM "user" WHERE username='vagner')),
																			   ('BI-PA1', 'Programování a algoritmizace 1',
																				(SELECT id FROM institution WHERE name='CVUT'),
																				(SELECT id FROM "user" WHERE username='vagner')),
																			   ('BIE-SP1', 'Team Software Project 1',
																				(SELECT id FROM institution WHERE name='CVUT'),
																				(SELECT id FROM "user" WHERE username='jaburjak')),
																			   ('BIE-SP2', 'Team Software Project 2',
																				(SELECT id FROM institution WHERE name='CVUT'),
																				(SELECT id FROM "user" WHERE username='jaburjak')),
																			   ('BI-SP1', 'Softwarový týmový projekt 1',
																				(SELECT id FROM institution WHERE name='CVUT'),
																				(SELECT id FROM "user" WHERE username='jaburjak')),
																			   ('BI-SP2', 'Softwarový týmový projekt 2',
																				(SELECT id FROM institution WHERE name='CVUT'),
																				(SELECT id FROM "user" WHERE username='jaburjak')),
																			   ('IDK, lol', 'Destroy it all',
																				(SELECT id FROM institution WHERE name='CNU'),
																				(SELECT id FROM "user" WHERE username='jaburjak')),
																			   ('HDGH', 'How did we get here?',
																				(SELECT id FROM institution WHERE name='CNU'),
																				(SELECT id FROM "user" WHERE username='jaburjak'));

-- ==============================
-- EXAM
-- ==============================
INSERT INTO exam (date, related_course_id, description) VALUES
															('2026-06-10 09:30:00',
															 (SELECT id FROM course WHERE abbreviation='BIE-PA1'),
															 'Let the fun begin!'),
															('6666-06-06 06:06:00',
															 (SELECT id FROM course WHERE abbreviation='BIE-PA1'),
															 'Chaos, Chaos!'),
															('6767-06-07 06:07:00',
															 (SELECT id FROM course WHERE abbreviation='HDGH'),
															 'Hmmm');

-- ==============================
-- EXAM_TEMPLATE
-- ==============================
INSERT INTO exam_template (date, related_course_template_id, description) VALUES
																			  ('2026-06-10 09:30:00',
																			   (SELECT id FROM course_template WHERE abbreviation='BIE-PA1' LIMIT 1),
																			   'Let the fun begin!'),
																			  ('6666-06-06 06:06:00',
																			   (SELECT id FROM course_template WHERE abbreviation='BIE-PA1' LIMIT 1),
																			   'Chaos, Chaos!'),
																			  ('2026-06-12 09:30:00',
																			   (SELECT id FROM course_template WHERE abbreviation='BI-PA1' LIMIT 1),
																			   'Ať zábava začne!'),
																			  ('2026-02-02 02:12:00',
																			   (SELECT id FROM course_template WHERE abbreviation='BI-PA1' LIMIT 1),
																			   'Chaos, Chaos!'),
																			  ('2026-02-02 02:19:00',
																			   (SELECT id FROM course_template WHERE abbreviation='IDK, lol' LIMIT 1),
																			   'Current date time, haha(help me)');

-- ==============================
-- TOPIC
-- ==============================
INSERT INTO topic (description, exam_id, progress, title) VALUES
															  ('Most important one',
															   (SELECT id FROM exam WHERE description='Let the fun begin!'),
															   0, 'How to not oversleep 101'),
															  ('I am good at this',
															   (SELECT id FROM exam WHERE description='Let the fun begin!'),
															   100, 'How to oversleep 101'),
															  ('Its tough',
															   (SELECT id FROM exam WHERE description='Chaos, Chaos!' LIMIT 1),
															   99, 'How to get goated');

-- ==============================
-- GOAL
-- ==============================
INSERT INTO goal ("end", start, topic_id) VALUES
	('2026-06-10 05:00:00',
	 '2026-06-10 02:00:00',
	 (SELECT id FROM topic WHERE title='How to not oversleep 101'));

-- ==============================
-- GRADE
-- ==============================
INSERT INTO grade (course_id, exam_id, grade, passed, points, date, description) VALUES
																					 (
																						 (SELECT id FROM course WHERE abbreviation='BIE-PA1'),
																						 NULL, 'F', NULL, NULL,
																						 '2026-02-02 02:22:00',
																						 'PA1 has no prerequisites btw'
																					 ),
																					 (
																						 NULL,
																						 (SELECT id FROM exam WHERE description='Let the fun begin!'),
																						 NULL, false, NULL,
																						 '2026-06-10 09:30:00',
																						 'Thought exam started at 9:30 PM'
																					 ),
																					 (
																						 NULL,
																						 (SELECT id FROM exam WHERE description='Chaos, Chaos!' LIMIT 1),
																						 'A', NULL, NULL,
																						 '2026-02-02 02:24:00',
																						 'Jakub is goated'
																					 ),
																					 (
																						 (SELECT id FROM course WHERE abbreviation='HDGH'),
																						 NULL, NULL, NULL, 1,
																						 '2026-02-02 02:28:00',
																						 'Good enough'
																					 ),
																					 (
																						 NULL,
																						 (SELECT id FROM exam WHERE description='Hmmm'),
																						 NULL, true, NULL,
																						 '6767-06-07 06:07:00',
																						 '67!'
																					 );
