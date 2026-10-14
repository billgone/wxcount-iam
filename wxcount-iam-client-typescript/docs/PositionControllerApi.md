# PositionControllerApi

All URIs are relative to *http://localhost:8080*

| Method | HTTP request | Description |
|------------- | ------------- | -------------|
| [**createEndpoint**](PositionControllerApi.md#createendpoint) | **POST** /api/iam/positions |  |
| [**deleteEndpoint**](PositionControllerApi.md#deleteendpoint) | **DELETE** /api/iam/positions/{id} |  |
| [**getById**](PositionControllerApi.md#getbyid) | **GET** /api/iam/positions/{id} |  |
| [**list1**](PositionControllerApi.md#list1) | **GET** /api/iam/positions |  |
| [**updateEndpoint1**](PositionControllerApi.md#updateendpoint1) | **PUT** /api/iam/positions/{id} |  |

## createEndpoint

> PositionResponse createEndpoint(positionCreateRequest)

### Example

```ts
import {
  Configuration,
  PositionControllerApi,
} from '@wxcount/iam-client';
import type { CreateEndpointRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new PositionControllerApi();

  const body = {
    // PositionCreateRequest
    positionCreateRequest: ...,
  } satisfies CreateEndpointRequest;

  try {
    const data = await api.createEndpoint(body);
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
| **positionCreateRequest** | [PositionCreateRequest](PositionCreateRequest.md) |  | |

### Return type

[**PositionResponse**](PositionResponse.md)

### Authorization

No authorization required

### HTTP request headers

- **Content-Type**: `application/json`
- **Accept**: `application/json`

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **201** | Created |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)

## deleteEndpoint

> deleteEndpoint(id)

### Example

```ts
import {
  Configuration,
  PositionControllerApi,
} from '@wxcount/iam-client';
import type { DeleteEndpointRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new PositionControllerApi();

  const body = {
    // string
    id: id_example,
  } satisfies DeleteEndpointRequest;

  try {
    const data = await api.deleteEndpoint(body);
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
| **id** | `string` |  | [Defaults to `undefined`] |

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

## getById

> PositionResponse getById(id)

### Example

```ts
import {
  Configuration,
  PositionControllerApi,
} from '@wxcount/iam-client';
import type { GetByIdRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new PositionControllerApi();

  const body = {
    // string
    id: id_example,
  } satisfies GetByIdRequest;

  try {
    const data = await api.getById(body);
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
| **id** | `string` |  | [Defaults to `undefined`] |

### Return type

[**PositionResponse**](PositionResponse.md)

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

## list1

> PageResultPositionResponse list1(keyword, page, size)

### Example

```ts
import {
  Configuration,
  PositionControllerApi,
} from '@wxcount/iam-client';
import type { List1Request } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new PositionControllerApi();

  const body = {
    // string (optional)
    keyword: keyword_example,
    // number (optional)
    page: 56,
    // number (optional)
    size: 56,
  } satisfies List1Request;

  try {
    const data = await api.list1(body);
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
| **keyword** | `string` |  | [Optional] [Defaults to `undefined`] |
| **page** | `number` |  | [Optional] [Defaults to `1`] |
| **size** | `number` |  | [Optional] [Defaults to `20`] |

### Return type

[**PageResultPositionResponse**](PageResultPositionResponse.md)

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

## updateEndpoint1

> PositionResponse updateEndpoint1(id, positionUpdateRequest)

### Example

```ts
import {
  Configuration,
  PositionControllerApi,
} from '@wxcount/iam-client';
import type { UpdateEndpoint1Request } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new PositionControllerApi();

  const body = {
    // string
    id: id_example,
    // PositionUpdateRequest
    positionUpdateRequest: ...,
  } satisfies UpdateEndpoint1Request;

  try {
    const data = await api.updateEndpoint1(body);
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
| **id** | `string` |  | [Defaults to `undefined`] |
| **positionUpdateRequest** | [PositionUpdateRequest](PositionUpdateRequest.md) |  | |

### Return type

[**PositionResponse**](PositionResponse.md)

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
