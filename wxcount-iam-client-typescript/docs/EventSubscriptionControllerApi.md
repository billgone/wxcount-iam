# EventSubscriptionControllerApi

All URIs are relative to *http://localhost:8080*

| Method | HTTP request | Description |
|------------- | ------------- | -------------|
| [**register**](EventSubscriptionControllerApi.md#register) | **POST** /api/event-subscriptions |  |
| [**unregister**](EventSubscriptionControllerApi.md#unregister) | **DELETE** /api/event-subscriptions |  |

## register

> EventSubscriptionResponse register(eventSubscriptionRequest)

### Example

```ts
import {
  Configuration,
  EventSubscriptionControllerApi,
} from '@wxcount/iam-client';
import type { RegisterRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new EventSubscriptionControllerApi();

  const body = {
    // EventSubscriptionRequest
    eventSubscriptionRequest: ...,
  } satisfies RegisterRequest;

  try {
    const data = await api.register(body);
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
| **eventSubscriptionRequest** | [EventSubscriptionRequest](EventSubscriptionRequest.md) |  | |

### Return type

[**EventSubscriptionResponse**](EventSubscriptionResponse.md)

### Authorization

No authorization required

### HTTP request headers

- **Content-Type**: `application/json`
- **Accept**: `*/*`

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | OK |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)

## unregister

> unregister(callbackUrl)

### Example

```ts
import {
  Configuration,
  EventSubscriptionControllerApi,
} from '@wxcount/iam-client';
import type { UnregisterRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new EventSubscriptionControllerApi();

  const body = {
    // string
    callbackUrl: callbackUrl_example,
  } satisfies UnregisterRequest;

  try {
    const data = await api.unregister(body);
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
| **callbackUrl** | `string` |  | [Defaults to `undefined`] |

### Return type

`void` (Empty response body)

### Authorization

No authorization required

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: Not defined

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **204** | No Content |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)
