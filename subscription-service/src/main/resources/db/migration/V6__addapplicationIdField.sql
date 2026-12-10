-- Step 1: Add the column allowing NULLs temporarily so it doesn't crash on existing rows
ALTER TABLE user_subscriptions 
ADD COLUMN application_id VARCHAR(36);

-- Step 2: Backfill existing data by looking up the application_id from the plans table
-- (Assuming your plans table is named 'subscription_plans')
UPDATE user_subscriptions us
JOIN subscription_plans sp ON us.subscription_plan_id = sp.id
SET us.application_id = sp.application_id;

-- Step 3: Now that all rows have data, lock it down to strictly NOT NULL
ALTER TABLE user_subscriptions 
MODIFY COLUMN application_id VARCHAR(36) NOT NULL;

-- Step 4: Create the index to make our new access-check query blazing fast
CREATE INDEX idx_usersub_app_id ON user_subscriptions (application_id);