-- V2__indexes.sql
CREATE INDEX idx_buildings_region ON buildings(region);
CREATE INDEX idx_buildings_statut ON buildings(statut);
CREATE INDEX idx_buildings_building_type ON buildings(building_type);
CREATE INDEX idx_buildings_archived_false ON buildings(archived) WHERE archived = false;

CREATE INDEX idx_occupancies_building_end_date ON occupancies(building_id, end_date);

CREATE INDEX idx_bails_statut_date_fin ON bails(statut, date_fin_bail);
