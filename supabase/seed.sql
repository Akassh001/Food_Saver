-- Non-login relational fixtures for local development. No passwords or real personal data.
insert into auth.users(instance_id,id,aud,role,email,encrypted_password,email_confirmed_at,created_at,updated_at)
values
('00000000-0000-0000-0000-000000000000','10000000-0000-0000-0000-000000000001','authenticated','authenticated','owner.one@foodsaver.local','',now(),now(),now()),
('00000000-0000-0000-0000-000000000000','10000000-0000-0000-0000-000000000002','authenticated','authenticated','owner.two@foodsaver.local','',now(),now(),now()),
('00000000-0000-0000-0000-000000000000','20000000-0000-0000-0000-000000000001','authenticated','authenticated','worker.one@foodsaver.local','',now(),now(),now()),
('00000000-0000-0000-0000-000000000000','20000000-0000-0000-0000-000000000002','authenticated','authenticated','worker.two@foodsaver.local','',now(),now(),now()),
('00000000-0000-0000-0000-000000000000','30000000-0000-0000-0000-000000000001','authenticated','authenticated','ngo.one@foodsaver.local','',now(),now(),now()),
('00000000-0000-0000-0000-000000000000','30000000-0000-0000-0000-000000000002','authenticated','authenticated','ngo.two@foodsaver.local','',now(),now(),now())
on conflict (id) do nothing;

insert into public.users(id,name,email,phone,role,status) values
('10000000-0000-0000-0000-000000000001','Kavya Owner','owner.one@foodsaver.local','+910000000001','hotel_owner','active'),
('10000000-0000-0000-0000-000000000002','Arun Owner','owner.two@foodsaver.local','+910000000002','hotel_owner','active'),
('20000000-0000-0000-0000-000000000001','Meera Worker','worker.one@foodsaver.local','+910000000003','worker','active'),
('20000000-0000-0000-0000-000000000002','Vijay Worker','worker.two@foodsaver.local','+910000000004','worker','pending'),
('30000000-0000-0000-0000-000000000001','Helping Hands User','ngo.one@foodsaver.local','+910000000005','ngo','active'),
('30000000-0000-0000-0000-000000000002','Annai Foundation User','ngo.two@foodsaver.local','+910000000006','ngo','active')
on conflict (id) do nothing;

insert into public.hotels(id,owner_id,name,description,address,latitude,longitude,food_type,capacity,phone) values
('40000000-0000-0000-0000-000000000001','10000000-0000-0000-0000-000000000001','Marina Grand Hotel','Local development donor','Triplicane, Chennai',13.0604,80.2779,'both','150 meals','+910000000011'),
('40000000-0000-0000-0000-000000000002','10000000-0000-0000-0000-000000000002','Green Leaf Residency','Local development donor','Mylapore, Chennai',13.0339,80.2690,'veg','80 meals','+910000000012')
on conflict (id) do nothing;

insert into public.ngos(id,user_id,name,description,address,latitude,longitude,food_type_needed,people_served,operating_hours,phone) values
('50000000-0000-0000-0000-000000000001','30000000-0000-0000-0000-000000000001','Helping Hands Chennai','Community meal support','Royapettah, Chennai',13.0527,80.2609,'both',120,'08:00-20:00','+910000000021'),
('50000000-0000-0000-0000-000000000002','30000000-0000-0000-0000-000000000002','Annai Community Foundation','Community food support','Teynampet, Chennai',13.0418,80.2341,'veg',75,'09:00-18:00','+910000000022')
on conflict (id) do nothing;

insert into public.worker_hotel_links(id,worker_id,hotel_id,status,reviewed_at,reviewed_by) values
('60000000-0000-0000-0000-000000000001','20000000-0000-0000-0000-000000000001','40000000-0000-0000-0000-000000000001','approved',now(),'10000000-0000-0000-0000-000000000001'),
('60000000-0000-0000-0000-000000000002','20000000-0000-0000-0000-000000000002','40000000-0000-0000-0000-000000000002','pending',null,null)
on conflict (id) do nothing;

insert into public.ngo_requests(id,ngo_id,food_type,quantity,description,status) values
('70000000-0000-0000-0000-000000000001','50000000-0000-0000-0000-000000000001','both','60 meals','Evening meal requirement','open'),
('70000000-0000-0000-0000-000000000002','50000000-0000-0000-0000-000000000002','veg','40 meals','Lunch requirement','open')
on conflict (id) do nothing;

insert into public.donations(id,hotel_id,ngo_id,worker_id,food_description,quantity,status,accepted_at,assigned_at,picked_up_at,delivered_at) values
('80000000-0000-0000-0000-000000000001','40000000-0000-0000-0000-000000000001','50000000-0000-0000-000000000001',null,'Rice and vegetable curry','50 meals','pending',null,null,null,null),
('80000000-0000-0000-0000-000000000002','40000000-0000-0000-0000-000000000001','50000000-0000-0000-0000-000000000001','20000000-0000-0000-0000-000000000001','Packed dinner','35 meals','assigned',now(),now(),null,null),
('80000000-0000-0000-0000-000000000003','40000000-0000-0000-0000-000000000001','50000000-0000-0000-0000-000000000002','20000000-0000-0000-0000-000000000001','Vegetable meals','25 meals','delivered',now()-interval '2 hours',now()-interval '90 minutes',now()-interval '60 minutes',now()-interval '20 minutes')
on conflict (id) do nothing;
