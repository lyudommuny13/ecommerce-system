---
sessionId: session-261129-204948-115e
---

# Manual fix

### First try
For the notification service running on Windows, set `rocketmq.name-server` in `notification-service/src/main/resources/application.yaml` to `localhost:9876`. If it already defaults to that, leave it and check that `ROCKETMQ_NAME_SERVER` does not override it. Restart the service and try again.

If it still fails, provide the new error. The previously observed unreachable broker address may require a separate fix. The assistant will not change application files or infrastructure.

# Delivery Steps

### Step 1: Check the NameServer setting
The Windows notification service uses `localhost:9876`.
- Check `application.yaml` and any `ROCKETMQ_NAME_SERVER` override.
- Change the setting yourself only if necessary.

### Step 2: Retry the notification
The service is restarted and the request is retried.
- Restart the notification service.
- If it still fails, share the new error for further diagnosis.