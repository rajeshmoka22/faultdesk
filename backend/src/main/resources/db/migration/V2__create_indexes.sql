create index idx_assets_station_id on assets (station_id);

create index idx_faults_asset_id on faults (asset_id);

create index idx_faults_created_at_id on faults (created_at desc, id desc);

create index idx_faults_status_severity_created_at on faults (status, severity, created_at desc, id desc);

create index idx_faults_severity_created_at on faults (severity, created_at desc, id desc);

create index idx_faults_reporter_id on faults (reporter_id, created_at DESC, id DESC);

create index idx_fault_history_fault_created_at on fault_history(fault_id, created_at asc, id asc);