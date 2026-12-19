-- Fonctionnalités d'Assia (US.M.3, US.M.4, US.MOD.1, US.SP.CHIR.1, US.P.S.9).
-- À exécuter UNE fois sur Supabase (SQL Editor) AVANT de lancer la nouvelle version :
-- avec ddl-auto=validate, l'appli refuse de démarrer si ces colonnes manquent.
-- Aucune donnée n'est supprimée : on ajoute des colonnes ou on agrandit des colonnes texte.

-- 1. US.M.3 : politique d'annulation du médecin
--    Le texte affiché aux patients dépasse 50 caractères (environ 120).
alter table utilisateur alter column politique type varchar(255);
alter table utilisateur add column if not exists type_annulation varchar(20);       -- AUCUNE, BLOCAGE ou SEANCE_DUE (vide = AUCUNE)
alter table utilisateur add column if not exists delai_annulation_heures integer;   -- en heures (vide = 0)

-- 2. US.SP.CHIR.1 : types de chirurgie du médecin (0, 1 ou 2), séparés par une virgule
--    Exemple : 'ORTHOPEDIQUE,CARDIAQUE'. Vide = pas référencé comme chirurgien.
alter table utilisateur add column if not exists types_chirurgie varchar(50);

-- 3. US.M.4 : nom du fichier du diplôme enregistré sur le serveur (plus long que 50 caractères)
alter table document alter column lien type varchar(255);

-- 4. US.P.S.9 : motif et statut des rendez-vous
alter table rendezvous add column if not exists motif varchar(255);
alter table rendezvous add column if not exists statut varchar(30);                 -- A_VENIR, TERMINE, ANNULE_PAR_PATIENT, ANNULE_PAR_MEDECIN, MANQUE (vide = A_VENIR)
