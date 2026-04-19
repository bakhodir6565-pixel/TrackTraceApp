BEGIN;

TRUNCATE TABLE
    operator_sessions,
    alert_events,
    asl_outbox,
    unit_assignments,
    boxes,
    pallets,
    open_boxes,
    tasks,
    production_order_items,
    production_orders,
    stations,
    operators,
    products
RESTART IDENTITY CASCADE;

COMMIT;