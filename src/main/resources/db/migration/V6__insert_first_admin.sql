INSERT INTO public.users
(id, first_name, last_name, email, "password", phone_number, birth_date, "role")
VALUES(1, 'main', 'admin', 'adminAddress@gmail.com', '$2a$10$Yhm26BJiiQ8.jJSdga4f8uejRUEcORWQPbPv9vvhuIm76RBNQo6VS', '9999999', null, 'ADMIN'::user_role);

INSERT INTO public.carts
(user_id)
VALUES( 1);