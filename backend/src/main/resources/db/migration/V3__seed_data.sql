-- 1. Users
insert into users (id, name, role)
values ('U-REP-1', 'Wei Ming Tan', 'REPORTER'),
       ('U-REP-2', 'Priya Nair', 'REPORTER'),
       ('U-ENG-1', 'Arjun Menon', 'ENGINEER'),
       ('U-ENG-2', 'Rachel Lim', 'ENGINEER');

-- 2. Stations
insert into stations (name, code, line_code, line_name)
values ('Jurong East', 'NS1', 'NSL', 'North-South Line'),
       ('Orchard', 'NS22', 'NSL', 'North-South Line'),
       ('Bugis', 'EW12', 'EWL', 'East-West Line'),
       ('Raffles Place', 'EW14', 'EWL', 'East-West Line'),
       ('Promenade', 'CC4', 'CCL', 'Circle Line');

-- 3. Assets
insert into assets (id, station_id, asset_type, description)
values ('AST-NS1-SIG-01',  (select id from stations where code = 'NS1'),  'SIGNAL',    'Platform A trackside signal head'),
       ('AST-NS1-ESC-02',  (select id from stations where code = 'NS1'),  'ESCALATOR', 'Concourse to Platform B up-escalator'),
       ('AST-NS22-ESC-01', (select id from stations where code = 'NS22'), 'ESCALATOR', 'Exit A street-level escalator'),
       ('AST-NS22-PSD-04', (select id from stations where code = 'NS22'), 'PSD',       'Southbound platform screen door #4'),
       ('AST-EW12-LFT-01', (select id from stations where code = 'EW12'), 'LIFT',      'Main concourse passenger lift'),
       ('AST-EW12-AFC-03', (select id from stations where code = 'EW12'), 'AFC_GATE',  'East entrance fare gate #3'),
       ('AST-EW14-PSD-02', (select id from stations where code = 'EW14'), 'PSD',       'Westbound platform screen door #2'),
       ('AST-EW14-ESC-05', (select id from stations where code = 'EW14'), 'ESCALATOR', 'Transfer bank escalator #5'),
       ('AST-CC4-SIG-02',  (select id from stations where code = 'CC4'),  'SIGNAL',    'Outer loop tunnel signal relay'),
       ('AST-CC4-LFT-01',  (select id from stations where code = 'CC4'),  'LIFT',      'Exit B accessibility lift');

-- 4. Faults (F-2001 to F-2012)
insert into faults (code, severity, status, description, asset_id, reporter_id, assignee_id, version, created_at, updated_at)
values ('F-2001', 'CRITICAL', 'IN_PROGRESS',
        'Platform screen door #4 fails to close fully after train departure; manual override engaged.',
        'AST-NS22-PSD-04', 'U-REP-1', 'U-ENG-1', 2,
        now() - interval '6 days', now() - interval '4 days'),

       ('F-2002', 'HIGH', 'OPEN',
        'Escalator #5 emitting loud metallic grinding noise near the upper comb plate.',
        'AST-EW14-ESC-05', 'U-REP-1', null, 0,
        now() - interval '5 days', now() - interval '5 days'),

       ('F-2003', 'MEDIUM', 'ASSIGNED',
        'Intermittent amber aspect flicker observed on Platform A trackside signal.',
        'AST-NS1-SIG-01', 'U-REP-2', 'U-ENG-2', 1,
        now() - interval '4 days 12 hours', now() - interval '4 days'),

       ('F-2004', 'LOW', 'RESOLVED',
        'Fare gate #3 card reader slow to respond to contactless bank cards.',
        'AST-EW12-AFC-03', 'U-REP-2', 'U-ENG-1', 3,
        now() - interval '4 days', now() - interval '2 days'),

       ('F-2005', 'HIGH', 'CLOSED',
        'Exit B lift stalled between concourse and street level; passengers safely evacuated.',
        'AST-CC4-LFT-01', 'U-REP-1', 'U-ENG-2', 4,
        now() - interval '3 days 18 hours', now() - interval '1 day'),

       ('F-2006', 'LOW', 'CLOSED',
        'Reported handrail misalignment on Platform B up-escalator.',
        'AST-NS1-ESC-02', 'U-REP-2', null, 1,
        now() - interval '3 days', now() - interval '2 days 20 hours'),

       ('F-2007', 'CRITICAL', 'OPEN',
        'Westbound PSD #2 obstruction sensor stuck active, delaying train dwell time.',
        'AST-EW14-PSD-02', 'U-REP-2', null, 0,
        now() - interval '2 days 10 hours', now() - interval '2 days 10 hours'),

       ('F-2008', 'MEDIUM', 'IN_PROGRESS',
        'Exit A escalator tripping emergency stop intermittently during peak hour load.',
        'AST-NS22-ESC-01', 'U-REP-1', 'U-ENG-2', 2,
        now() - interval '2 days', now() - interval '18 hours'),

       ('F-2009', 'HIGH', 'ASSIGNED',
        'Outer loop signal relay telemetry dropping packets every 15 minutes.',
        'AST-CC4-SIG-02', 'U-REP-1', 'U-ENG-1', 1,
        now() - interval '1 day 12 hours', now() - interval '1 day'),

       ('F-2010', 'MEDIUM', 'OPEN',
        'Main concourse lift door closes noticeably slower than standard timing.',
        'AST-EW12-LFT-01', 'U-REP-2', null, 0,
        now() - interval '18 hours', now() - interval '18 hours'),

       ('F-2011', 'LOW', 'RESOLVED',
        'Step demarcation light flickering on lower landing of Platform B escalator.',
        'AST-NS1-ESC-02', 'U-REP-1', 'U-ENG-1', 3,
        now() - interval '12 hours', now() - interval '3 hours'),

       ('F-2012', 'HIGH', 'OPEN',
        'Unusual vibration detected on Exit A escalator handrail drive.',
        'AST-NS22-ESC-01', 'U-REP-2', null, 0,
        now() - interval '2 hours', now() - interval '2 hours');

-- 5. Fault History
insert into fault_history (fault_id, from_status, to_status, changed_by, note, created_at)
values
    -- F-2001: OPEN -> ASSIGNED -> IN_PROGRESS
    ((select id from faults where code = 'F-2001'), null, 'OPEN', 'U-REP-1', 'Initial fault report submitted.', now() - interval '6 days'),
    ((select id from faults where code = 'F-2001'), 'OPEN', 'ASSIGNED', 'U-ENG-1', 'Assigned to Arjun Menon for urgent PSD inspection.', now() - interval '5 days 22 hours'),
    ((select id from faults where code = 'F-2001'), 'ASSIGNED', 'IN_PROGRESS', 'U-ENG-1', 'Isolated door #4 drive belt and inspecting limit switch.', now() - interval '4 days'),

    -- F-2002: OPEN
    ((select id from faults where code = 'F-2002'), null, 'OPEN', 'U-REP-1', 'Initial fault report submitted.', now() - interval '5 days'),

    -- F-2003: OPEN -> ASSIGNED
    ((select id from faults where code = 'F-2003'), null, 'OPEN', 'U-REP-2', 'Initial fault report submitted.', now() - interval '4 days 12 hours'),
    ((select id from faults where code = 'F-2003'), 'OPEN', 'ASSIGNED', 'U-ENG-2', 'Assigned to Rachel Lim for night engineering window.', now() - interval '4 days'),

    -- F-2004: OPEN -> ASSIGNED -> IN_PROGRESS -> RESOLVED
    ((select id from faults where code = 'F-2004'), null, 'OPEN', 'U-REP-2', 'Initial fault report submitted.', now() - interval '4 days'),
    ((select id from faults where code = 'F-2004'), 'OPEN', 'ASSIGNED', 'U-ENG-1', 'Assigned to Arjun Menon.', now() - interval '3 days 20 hours'),
    ((select id from faults where code = 'F-2004'), 'ASSIGNED', 'IN_PROGRESS', 'U-ENG-1', 'Running diagnostics on NFC reader module.', now() - interval '3 days'),
    ((select id from faults where code = 'F-2004'), 'IN_PROGRESS', 'RESOLVED', 'U-ENG-1', 'Replaced NFC antenna board and verified 20 consecutive taps.', now() - interval '2 days'),

    -- F-2005: OPEN -> ASSIGNED -> IN_PROGRESS -> RESOLVED -> CLOSED
    ((select id from faults where code = 'F-2005'), null, 'OPEN', 'U-REP-1', 'Initial fault report submitted.', now() - interval '3 days 18 hours'),
    ((select id from faults where code = 'F-2005'), 'OPEN', 'ASSIGNED', 'U-ENG-2', 'Assigned to Rachel Lim.', now() - interval '3 days 17 hours'),
    ((select id from faults where code = 'F-2005'), 'ASSIGNED', 'IN_PROGRESS', 'U-ENG-2', 'Reset safety gear and inspecting hoist motor encoder.', now() - interval '3 days 12 hours'),
    ((select id from faults where code = 'F-2005'), 'IN_PROGRESS', 'RESOLVED', 'U-ENG-2', 'Replaced faulty encoder and completed load test.', now() - interval '2 days'),
    ((select id from faults where code = 'F-2005'), 'RESOLVED', 'CLOSED', 'U-ENG-2', '24-hour burn-in passed with zero trips.', now() - interval '1 day'),

    -- F-2006: OPEN -> CLOSED (direct close with reason)
    ((select id from faults where code = 'F-2006'), null, 'OPEN', 'U-REP-2', 'Initial fault report submitted.', now() - interval '3 days'),
    ((select id from faults where code = 'F-2006'), 'OPEN', 'CLOSED', 'U-ENG-1', 'Duplicate report; verified handrail tension within spec on site.', now() - interval '2 days 20 hours'),

    -- F-2007: OPEN
    ((select id from faults where code = 'F-2007'), null, 'OPEN', 'U-REP-2', 'Initial fault report submitted.', now() - interval '2 days 10 hours'),

    -- F-2008: OPEN -> ASSIGNED -> IN_PROGRESS
    ((select id from faults where code = 'F-2008'), null, 'OPEN', 'U-REP-1', 'Initial fault report submitted.', now() - interval '2 days'),
    ((select id from faults where code = 'F-2008'), 'OPEN', 'ASSIGNED', 'U-ENG-2', 'Assigned to Rachel Lim.', now() - interval '1 day 20 hours'),
    ((select id from faults where code = 'F-2008'), 'ASSIGNED', 'IN_PROGRESS', 'U-ENG-2', 'Reviewing PLC fault logs for skirt-switch triggers.', now() - interval '18 hours'),

    -- F-2009: OPEN -> ASSIGNED
    ((select id from faults where code = 'F-2009'), null, 'OPEN', 'U-REP-1', 'Initial fault report submitted.', now() - interval '1 day 12 hours'),
    ((select id from faults where code = 'F-2009'), 'OPEN', 'ASSIGNED', 'U-ENG-1', 'Assigned to Arjun Menon.', now() - interval '1 day'),

    -- F-2010: OPEN
    ((select id from faults where code = 'F-2010'), null, 'OPEN', 'U-REP-2', 'Initial fault report submitted.', now() - interval '18 hours'),

    -- F-2011: OPEN -> ASSIGNED -> IN_PROGRESS -> RESOLVED
    ((select id from faults where code = 'F-2011'), null, 'OPEN', 'U-REP-1', 'Initial fault report submitted.', now() - interval '12 hours'),
    ((select id from faults where code = 'F-2011'), 'OPEN', 'ASSIGNED', 'U-ENG-1', 'Assigned to Arjun Menon.', now() - interval '10 hours'),
    ((select id from faults where code = 'F-2011'), 'ASSIGNED', 'IN_PROGRESS', 'U-ENG-1', 'Replacing LED strip and ballast.', now() - interval '6 hours'),
    ((select id from faults where code = 'F-2011'), 'IN_PROGRESS', 'RESOLVED', 'U-ENG-1', 'Replaced LED module; lighting stable.', now() - interval '3 hours'),

    -- F-2012: OPEN
    ((select id from faults where code = 'F-2012'), null, 'OPEN', 'U-REP-2', 'Initial fault report submitted.', now() - interval '2 hours');