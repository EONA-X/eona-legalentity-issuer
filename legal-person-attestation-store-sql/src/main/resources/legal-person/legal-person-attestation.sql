CREATE TABLE IF NOT EXISTS legal_person_attestation
(
    id                                varchar default gen_random_uuid() not null,
    holder_id                         varchar                           not null,
    name                              varchar,
    registration_number_type          varchar                           not null,
    registration_number_value         varchar                           not null,
    legal_address_country_code        char(2)                           not null,
    headquarters_address_country_code char(2)                           not null,
    constraint legal_person_attestation_pk primary key (id),
    constraint legal_person_attestation_holder_uq unique (holder_id),
    constraint legal_person_attestation_type_ck check (registration_number_type in ('VAT_ID', 'LEI', 'EORI')),
    constraint legal_person_attestation_legal_cc_ck check (legal_address_country_code ~ '^[A-Z]{2}$'),
    constraint legal_person_attestation_hq_cc_ck check (headquarters_address_country_code ~ '^[A-Z]{2}$')
);
