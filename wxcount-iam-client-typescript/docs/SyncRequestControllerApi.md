# SyncRequestControllerApi

All URIs are relative to *http://localhost:8080*

| Method | HTTP request | Description |
|------------- | ------------- | -------------|
| [**requestSync**](SyncRequestControllerApi.md#requestsync) | **POST** /api/admin/events/sync |  |

## requestSync

> requestSync(syncRequestRequest)

### Example

```ts
import {
  Configuration,
  SyncRequestControllerApi,
} from '@wxcount/iam-client';
import type { RequestSyncRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new SyncRequestControllerApi();

  const body = {
    // SyncRequestRequest
    syncRequestRequest: ...,
  } satisfies RequestSyncRequest;

  try {
    const data = await api.requestSync(body);
    console.log(data);
  } catch (error) {
    console.error(error);
  }
}

// Run the test
example().catch(console.error);
```

### Parameters

| Name | Type | Description  | Notes |
|------------- | ------------- | ------------- | -------------|
| **syncRequestRequest** | [SyncRequestRequest](SyncRequestRequest.md) |  | |

### Return type

`void` (Empty response body)

### Authorization

No authorization required

### HTTP request headers

- **Content-Type**: `application/json`
- **Accept**: Not defined

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **202** | Accepted |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)
