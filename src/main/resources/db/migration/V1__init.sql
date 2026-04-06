CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

CREATE TABLE buildings (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    identifiant_sigbae VARCHAR(255) NOT NULL UNIQUE,
    code VARCHAR(255) UNIQUE,
    building_type VARCHAR(50) NOT NULL,
    statut VARCHAR(50) NOT NULL,
    region VARCHAR(255),
    localisation VARCHAR(255),
    adresse TEXT,
    ref_affectation VARCHAR(255),
    nbre_batiments INTEGER,
    ref_parcelle VARCHAR(255),
    lat DOUBLE PRECISION,
    lng DOUBLE PRECISION,
    coord_utm_e VARCHAR(50),
    coord_utm_n VARCHAR(50),
    observations TEXT,
    archived BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT check_statut_expire_only_for_bailler CHECK (
        (building_type = 'BAILLER' AND statut = 'EXPIRE') OR (statut != 'EXPIRE')
    )
);

CREATE TABLE occupancies (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    building_id UUID NOT NULL REFERENCES buildings(id),
    occupant VARCHAR(255) NOT NULL,
    usage VARCHAR(255) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE,
    ref_document VARCHAR(255),
    notes TEXT,
    changed_by VARCHAR(255),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE history_events (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    building_id UUID NOT NULL REFERENCES buildings(id),
    event_type VARCHAR(50) NOT NULL,
    old_value JSONB,
    new_value JSONB,
    changed_by VARCHAR(255),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE bails (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    building_id UUID NOT NULL UNIQUE REFERENCES buildings(id),
    proprietaire_nom VARCHAR(255) NOT NULL,
    proprietaire_contact VARCHAR(255),
    proprietaire_adresse TEXT,
    num_contrat_bail VARCHAR(255) NOT NULL UNIQUE,
    date_debut_bail DATE NOT NULL,
    date_fin_bail DATE NOT NULL,
    montant_loyer NUMERIC(19, 2) NOT NULL,
    periodicite VARCHAR(50) NOT NULL,
    statut VARCHAR(50) NOT NULL,
    conditions_bail TEXT,
    doc_bail_url VARCHAR(255),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Un bail ne peut exister que si le bâtiment est de type BAILLER
-- On fait ça via une fonction car PostgreSQL CHECK constraint ne peut pas faire de JOIN.
-- Alternative via CHECK sur une vue n'est pas possible directement sans trigger.
-- Conformément aux exigences: "CHECK CONSTRAINT bails : un bail ne peut exister que si le bâtiment est BAILLER"
-- Dans PostgreSQL, on peut utiliser un trigger ou faire la contrainte au niveau de l'API.
-- Pour se conformer à la consigne via fonction + trigger:
CREATE OR REPLACE FUNCTION check_bail_building_type()
RETURNS trigger AS $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM buildings WHERE id = NEW.building_id AND building_type = 'BAILLER') THEN
        RAISE EXCEPTION 'Un bail ne peut exister que si le bâtiment est de type BAILLER';
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trigger_check_bail_building_type
BEFORE INSERT OR UPDATE ON bails
FOR EACH ROW EXECUTE FUNCTION check_bail_building_type();
