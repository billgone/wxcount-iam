# ProvisioningControllerApi

All URIs are relative to *http://localhost:8080*

| Method | HTTP request | Description |
|------------- | ------------- | -------------|
| [**approve**](ProvisioningControllerApi.md#approveoperation) | **PUT** /api/platform/provisioning/requests/{id}/approve |  |
| [**create**](ProvisioningControllerApi.md#create) | **POST** /api/platform/provisioning/requests |  |
| [**get1**](ProvisioningControllerApi.md#get1) | **GET** /api/platform/provisioning/requests/{id} |  |
| [**list**](ProvisioningControllerApi.md#list) | **GET** /api/platform/provisioning/requests |  |
| [**reject**](ProvisioningControllerApi.md#rejectoperation) | **PUT** /api/platform/provisioning/requests/{id}/reject |  |

## approve

> ProvisioningResponse approve(id, approveRequest)

### Example

```ts
import {
  Configuration,
  ProvisioningControllerApi,
} from '@wxcount/iam-client';
import type { ApproveOperationRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new ProvisioningControllerApi();

  const body = {
    // number
    id: 789,
    // ApproveRequest (optional)
    approveRequest: ...,
  } satisfies ApproveOperationRequest;

  try {
    const data = await api.approve(body);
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
| **id** | `number` |  | [Defaults to `undefined`] |
| **approveRequest** | [ApproveRequest](ApproveRequest.md) |  | [Optional] |

### Return type

[**ProvisioningResponse**](ProvisioningResponse.md)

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

## create

> ProvisioningResponse create(createProvisioningRequest)

### Example

```ts
import {
  Configuration,
  ProvisioningControllerApi,
} from '@wxcount/iam-client';
import type { CreateRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new ProvisioningControllerApi();

  const body = {
    // CreateProvisioningRequest
    createProvisioningRequest: ...,
  } satisfies CreateRequest;

  try {
    const data = await api.create(body);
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
| **createProvisioningRequest** | [CreateProvisioningRequest](CreateProvisioningRequest.md) |  | |

### Return type

[**ProvisioningResponse**](ProvisioningResponse.md)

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

## get1

> ProvisioningResponse get1(id)

### Example

```ts
import {
  Configuration,
  ProvisioningControllerApi,
} from '@wxcount/iam-client';
import type { Get1Request } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new ProvisioningControllerApi();

  const body = {
    // number
    id: 789,
  } satisfies Get1Request;

  try {
    const data = await api.get1(body);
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
| **id** | `number` |  | [Defaults to `undefined`] |

### Return type

[**ProvisioningResponse**](ProvisioningResponse.md)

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

## list

> Array&lt;ProvisioningResponse&gt; list(status, requestType)

### Example

```ts
import {
  Configuration,
  ProvisioningControllerApi,
} from '@wxcount/iam-client';
import type { ListRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new ProvisioningControllerApi();

  const body = {
    // 'pending' | 'approved' | 'rejected' | 'in_progress' | 'completed' | 'failed' (optional)
    status: status_example,
    // 'create_tenant' | 'resize_storage' | 'change_plan' | 'purge_data' | 'toggle_status' (optional)
    requestType: requestType_example,
  } satisfies ListRequest;

  try {
    const data = await api.list(body);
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
| **status** | `pending`, `approved`, `rejected`, `in_progress`, `completed`, `failed` |  | [Optional] [Defaults to `undefined`] [Enum: pending, approved, rejected, in_progress, completed, failed] |
| **requestType** | `create_tenant`, `resize_storage`, `change_plan`, `purge_data`, `toggle_status` |  | [Optional] [Defaults to `undefined`] [Enum: create_tenant, resize_storage, change_plan, purge_data, toggle_status] |

### Return type

[**Array&lt;ProvisioningResponse&gt;**](ProvisioningResponse.md)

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

## reject

> ProvisioningResponse reject(id, rejectRequest)

### Example

```ts
import {
  Configuration,
  ProvisioningControllerApi,
} from '@wxcount/iam-client';
import type { RejectOperationRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new ProvisioningControllerApi();

  const body = {
    // number
    id: 789,
    // RejectRequest (optional)
    rejectRequest: ...,
  } satisfies RejectOperationRequest;

  try {
    const data = await api.reject(body);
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
| **id** | `number` |  | [Defaults to `undefined`] |
| **rejectRequest** | [RejectRequest](RejectRequest.md) |  | [Optional] |

### Return type

[**ProvisioningResponse**](ProvisioningResponse.md)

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
