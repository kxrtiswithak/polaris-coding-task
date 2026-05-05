INSERT INTO dog_status (id, code, label) VALUES
  (1, 'IN_TRAINING', 'In Training'),
  (2, 'IN_SERVICE',  'In Service'),
  (3, 'RETIRED',     'Retired'),
  (4, 'LEFT',        'Left');

INSERT INTO leaving_reason (id, code, label) VALUES
  (1, 'TRANSFERRED',         'Transferred'),
  (2, 'RETIRED_PUT_DOWN',    'Retired (Put Down)'),
  (3, 'KIA',                 'KIA'),
  (4, 'REJECTED',            'Rejected'),
  (5, 'RETIRED_REHOUSED',    'Retired (Re-housed)'),
  (6, 'DIED',                'Died');
