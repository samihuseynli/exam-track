DELETE FROM institution_user WHERE true;
DELETE FROM exam_template WHERE true;
DELETE FROM course_template WHERE true;
DELETE FROM institution WHERE true;
DELETE FROM goal WHERE true;
DELETE FROM topic WHERE true;
DELETE FROM exam WHERE true;
DELETE FROM course WHERE true;
DELETE FROM "user" WHERE true;

SELECT setval('public.user_id_seq', 1, false);
SELECT setval('public.institution_id_seq', 1, false);
SELECT setval('public.course_id_seq', 1, false);
SELECT setval('public.course_template_id_seq', 1, false);
SELECT setval('public.exam_id_seq', 1, false);
SELECT setval('public.exam_template_id_seq', 1, false);
SELECT setval('public.topic_id_seq', 1, false);
SELECT setval('public.goal_id_seq', 1, false);
SELECT setval('public.grade_id_seq', 1, false);

