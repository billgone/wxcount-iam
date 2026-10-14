# PlatformConfigControllerApi

All URIs are relative to *http://localhost:8080*

| Method | HTTP request | Description |
|------------- | ------------- | -------------|
| [**listEndpoint1**](PlatformConfigControllerApi.md#listendpoint1) | **GET** /api/system/config/platform |  |
| [**updateEndpoint**](PlatformConfigControllerApi.md#updateendpoint) | **PUT** /api/system/config/platform/{configKey} |  |

## listEndpoint1

> Array&lt;PlatformConfigResponse&gt; listEndpoint1()

### Example

```ts
import {
  Configuration,
  PlatformConfigControllerApi,
} from '@wxcount/iam-client';
import type { ListEndpoint1Request } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new PlatformConfigControllerApi();

  try {
    const data = await api.listEndpoint1();
    console.log(data);
  } catch (error) {
    console.error(error);
  }
}

// Run the test
example().catch(console.error);
```

### Parameters

This endpoint does not need any parameter.

### Return type

[**Array&lt;PlatformConfigResponse&gt;**](PlatformConfigResponse.md)

### Authorization

No authorization required

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `application/json`

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | OK |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)

## updateEndpoint

> PlatformConfigResponse updateEndpoint(configKey, platformConfigUpdateRequest)

### Example

```ts
import {
  Configuration,
  PlatformConfigControllerApi,
} from '@wxcount/iam-client';
import type { UpdateEndpointRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new PlatformConfigControllerApi();

  const body = {
    // string
    configKey: configKey_example,
    // PlatformConfigUpdateRequest
    platformConfigUpdateRequest: ...,
  } satisfies UpdateEndpointRequest;

  try {
    const data = await api.updateEndpoint(body);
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
| **configKey** | `string` |  | [Defaults to `undefined`] |
| **platformConfigUpdateRequest** | [PlatformConfigUpdateRequest](PlatformConfigUpdateRequest.md) |  | |

### Return type

[**PlatformConfigResponse**](PlatformConfigResponse.md)

### Authorization

No authorization required

### HTTP request headers

- **Content-Type**: `application/json`
- **Accept**: `application/json`

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | OK |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)
