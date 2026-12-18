-- Modèle du prototype (Utilisateur abstraite + Patient, Medecin, Moderateur, Laboratoire,
-- Administrateur), date de naissance, statut médecin, CGU.
-- À exécuter UNE fois sur Supabase (SQL Editor) AVANT de lancer la nouvelle version :
-- avec ddl-auto=validate, l'appli refuse de démarrer si ces colonnes manquent.

-- 1. Vérification : la colonne role choisit la classe Java de chaque compte.
--    Elle doit contenir exactement PATIENT, MEDECIN, MODERATEUR, LABORATOIRE ou ADMINISTRATEUR.
--    Cette requête doit renvoyer 0 ligne ; sinon, corriger ces comptes avant de lancer l'appli
--    (un compte avec un autre rôle, ou sans rôle, ne peut plus être chargé).
select code, adressemail, role from utilisateur
where role is null
   or role not in ('PATIENT', 'MEDECIN', 'MODERATEUR', 'LABORATOIRE', 'ADMINISTRATEUR');

-- 2. Nouvelles colonnes (nullables : chacune ne concerne qu'une sous-classe)
alter table utilisateur add column if not exists date_naissance date;                -- Patient
alter table utilisateur add column if not exists cgu_acceptees boolean;              -- Patient
alter table utilisateur add column if not exists statut_verification varchar(20);   -- Medecin
alter table utilisateur add column if not exists motif_refus varchar(255);          -- Medecin
alter table utilisateur add column if not exists raison_sociale varchar(50);        -- Laboratoire

-- 3. Médecins déjà en base : EN_ATTENTE, comme un nouvel inscrit
--    (aucun n'a encore été vérifié par un modérateur).
update utilisateur set statut_verification = 'EN_ATTENTE'
where role = 'MEDECIN' and statut_verification is null;
