CREATE OR REPLACE FUNCTION iam_user_soft_delete_cascade_accounts()
RETURNS TRIGGER AS $$
DECLARE
    schema_name TEXT;
BEGIN
    IF OLD.deleted_at IS NULL AND NEW.deleted_at IS NOT NULL THEN
        schema_name := TG_TABLE_SCHEMA;
        EXECUTE format(
            'UPDATE %I.iam_account SET deleted_at = $1, updated_at = CURRENT_TIMESTAMP, version = version + 1, status = %L WHERE user_id = $2 AND deleted_at IS NULL',
            schema_name, 'inactive'
        ) USING NEW.deleted_at, NEW.id;
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_iam_user_soft_delete_cascade_accounts
    AFTER UPDATE OF deleted_at ON iam_user
    FOR EACH ROW
    EXECUTE FUNCTION iam_user_soft_delete_cascade_accounts();

COMMENT ON FUNCTION iam_user_soft_delete_cascade_accounts() IS
    'iter1-1 review #10：iam_user 软删时同步软删关联 iam_account（DB 层兜底，应用层 1.3+ 也应同步）';
COMMENT ON TRIGGER trg_iam_user_soft_delete_cascade_accounts ON iam_user IS
    'AFTER UPDATE OF deleted_at 触发 iam_user_soft_delete_cascade_accounts()';
