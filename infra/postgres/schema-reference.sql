-- Schema PHYSIQUE reel (pg_dump --schema-only) genere par Hibernate a partir
-- des entites JPA. Reference pour le MPD ; en production il serait gere par Flyway.

-- ===================== auth_db =====================
CREATE TABLE app_user (
    id bigint NOT NULL,
    email character varying(255) NOT NULL,
    enabled boolean NOT NULL,
    fournisseur_ref_id bigint,
    password character varying(255) NOT NULL,
    role character varying(255) NOT NULL,
    username character varying(255) NOT NULL,
    CONSTRAINT app_user_role_check CHECK (((role)::text = ANY ((ARRAY['EMPLOYE'::character varying, 'MANAGER'::character varying, 'ADMIN'::character varying, 'FOURNISSEUR'::character varying])::text[])))
);
ALTER TABLE app_user ADD CONSTRAINT app_user_pkey PRIMARY KEY (id);
ALTER TABLE app_user ADD CONSTRAINT uk1j9d9a06i600gd43uu3km82jw UNIQUE (email);
ALTER TABLE app_user ADD CONSTRAINT uk3k4cplvh82srueuttfkwnylq0 UNIQUE (username);

-- ===================== stock_db =====================
CREATE TABLE category (
    id bigint NOT NULL,
    name character varying(255) NOT NULL
);
CREATE TABLE location (
    id bigint NOT NULL,
    description character varying(255),
    name character varying(255) NOT NULL
);
CREATE TABLE movement (
    id bigint NOT NULL,
    movement_date timestamp(6) without time zone NOT NULL,
    quantity integer NOT NULL,
    reason character varying(255),
    type character varying(255) NOT NULL,
    username character varying(255) NOT NULL,
    product_id bigint NOT NULL,
    CONSTRAINT movement_type_check CHECK (((type)::text = ANY ((ARRAY['IN'::character varying, 'OUT'::character varying, 'TRANSFER'::character varying, 'ADJUSTMENT'::character varying])::text[])))
);
CREATE TABLE product (
    id bigint NOT NULL,
    description character varying(255),
    minimum_quantity integer NOT NULL,
    name character varying(255) NOT NULL,
    price numeric(38,2) NOT NULL,
    reference character varying(255) NOT NULL,
    category_id bigint NOT NULL,
    supplier_id bigint NOT NULL
);
CREATE TABLE stock (
    id bigint NOT NULL,
    quantity integer NOT NULL,
    version bigint DEFAULT 0 NOT NULL,
    location_id bigint NOT NULL,
    product_id bigint NOT NULL
);
CREATE TABLE supplier (
    id bigint NOT NULL,
    address character varying(255),
    email character varying(255) NOT NULL,
    name character varying(255) NOT NULL,
    phone character varying(255)
);
ALTER TABLE category ADD CONSTRAINT category_pkey PRIMARY KEY (id);
ALTER TABLE location ADD CONSTRAINT location_pkey PRIMARY KEY (id);
ALTER TABLE movement ADD CONSTRAINT movement_pkey PRIMARY KEY (id);
ALTER TABLE product ADD CONSTRAINT product_pkey PRIMARY KEY (id);
ALTER TABLE stock ADD CONSTRAINT stock_pkey PRIMARY KEY (id);
ALTER TABLE supplier ADD CONSTRAINT supplier_pkey PRIMARY KEY (id);
ALTER TABLE category ADD CONSTRAINT uk46ccwnsi9409t36lurvtyljak UNIQUE (name);
ALTER TABLE stock ADD CONSTRAINT uk5tiya6qp7m6ipwtof6ijnjtqw UNIQUE (product_id, location_id);
ALTER TABLE product ADD CONSTRAINT uk8e1qnovtpadb8tkvvco48qox1 UNIQUE (reference);
ALTER TABLE supplier ADD CONSTRAINT ukg7qiwwu4vpciysmeeyme9gg1d UNIQUE (email);
ALTER TABLE product ADD CONSTRAINT fk1mtsbur82frn64de7balymq9s FOREIGN KEY (category_id) REFERENCES category(id);
ALTER TABLE product ADD CONSTRAINT fk2kxvbr72tmtscjvyp9yqb12by FOREIGN KEY (supplier_id) REFERENCES supplier(id);
ALTER TABLE movement ADD CONSTRAINT fk3s6v0sledslv28calvywr9m2o FOREIGN KEY (product_id) REFERENCES product(id);
ALTER TABLE stock ADD CONSTRAINT fk6t3m0kaf6fubuus331gf7xmn8 FOREIGN KEY (location_id) REFERENCES location(id);
ALTER TABLE stock ADD CONSTRAINT fkjghkvw2snnsr5gpct0of7xfcf FOREIGN KEY (product_id) REFERENCES product(id);

-- ===================== order_db =====================
CREATE TABLE purchase_order (
    id bigint NOT NULL,
    actual_delivery_date timestamp(6) without time zone,
    expected_delivery_date date,
    order_date timestamp(6) without time zone NOT NULL,
    product_id bigint NOT NULL,
    quantity integer NOT NULL,
    shipped_date timestamp(6) without time zone,
    status character varying(255) NOT NULL,
    supplier_id bigint NOT NULL,
    CONSTRAINT purchase_order_status_check CHECK (((status)::text = ANY ((ARRAY['COMMANDEE'::character varying, 'EXPEDIEE'::character varying, 'EN_LIVRAISON'::character varying, 'LIVREE'::character varying])::text[])))
);
ALTER TABLE purchase_order ADD CONSTRAINT purchase_order_pkey PRIMARY KEY (id);

-- ===================== messaging_db =====================
CREATE TABLE conversation (
    id bigint NOT NULL,
    created_at timestamp(6) without time zone NOT NULL,
    user1_username character varying(255) NOT NULL,
    user2_username character varying(255) NOT NULL
);
CREATE TABLE message (
    id bigint NOT NULL,
    content character varying(2000) NOT NULL,
    read boolean NOT NULL,
    sender_username character varying(255) NOT NULL,
    sent_at timestamp(6) without time zone NOT NULL,
    conversation_id bigint NOT NULL
);
ALTER TABLE conversation ADD CONSTRAINT conversation_pkey PRIMARY KEY (id);
ALTER TABLE message ADD CONSTRAINT message_pkey PRIMARY KEY (id);
ALTER TABLE conversation ADD CONSTRAINT uknjlp1q8uy2ceee6hh2up59spo UNIQUE (user1_username, user2_username);
ALTER TABLE message ADD CONSTRAINT fk6yskk3hxw5sklwgi25y6d5u1l FOREIGN KEY (conversation_id) REFERENCES conversation(id);
