INSERT INTO asset (asset_class, symbol) VALUES ('STOCK', 'AAPL');
INSERT INTO asset (asset_class, symbol) VALUES ('STOCK', 'GOOG');
INSERT INTO asset (asset_class, symbol) VALUES ('BOND', 'US10Y');

INSERT INTO portfolio (portfolio_name, created_date) VALUES ('Tech Growth', '2025-12-24');


INSERT INTO portfolio_asset (portfolio_id, asset_id, current_allocation, target_allocation) 
VALUES (1, 1, 50.00, 50.00);
INSERT INTO portfolio_asset (portfolio_id, asset_id, current_allocation, target_allocation) 
VALUES (1, 2, 50.00, 50.00);

INSERT INTO tax_lot (portfolio_id, asset_id, quantity, buy_price, buy_date, short_term) 
VALUES (1, 1, 100, 150.50, '2025-12-01', TRUE);
INSERT INTO tax_lot (portfolio_id, asset_id, quantity, buy_price, buy_date, short_term) 
VALUES (1, 2, 50, 2500.75, '2025-12-05', FALSE);
