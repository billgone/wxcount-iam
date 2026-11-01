# BusinessSystemApiControllerApi

All URIs are relative to *http://localhost:8080*

| Method | HTTP request | Description |
|------------- | ------------- | -------------|
| [**internalFindTenant**](BusinessSystemApiControllerApi.md#internalfindtenant) | **GET** /internal/tenants/{code} |  |
| [**internalListPlatformConfig**](BusinessSystemApiControllerApi.md#internallistplatformconfig) | **GET** /internal/platform-config |  |
| [**internalListProvisioningRequests**](BusinessSystemApiControllerApi.md#internallistprovisioningrequests) | **GET** /internal/provisioning/requests |  |
| [**internalListTenants**](BusinessSystemApiControllerApi.md#internallisttenants) | **GET** /internal/tenants |  |
| [**internalReopenProvisioningForReconcile**](BusinessSystemApiControllerApi.md#internalreopenprovisioningforreconcile) | **POST** /internal/provisioning/{requestId}/reconcile-reopen |  |
| [**internalReportBusinessStatus**](BusinessSystemApiControllerApi.md#internalreportbusinessstatus) | **POST** /internal/provisioning/{requestId}/business-status |  |
| [**internalRetryBusinessProvisioning**](BusinessSystemApiControllerApi.md#internalretrybusinessprovisioning) | **POST** /internal/provisioning/requests/{requestId}/retry |  |
| [**internalTriggerBusinessProvisioning**](BusinessSystemApiControllerApi.md#internaltriggerbusinessprovisioning) | **POST** /internal/provisioning/requests/{requestId}/trigger |  |

## internalFindTenant

> TenantDto internalFindTenant(code)

### Example

```ts
import {
  Configuration,
  BusinessSystemApiControllerApi,
} from '@wxcount/iam-client';
import type { InternalFindTenantRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new BusinessSystemApiControllerApi();

  const body = {
    // string
    code: code_example,
  } satisfies InternalFindTenantRequest;

  try {
    const data = await api.internalFindTenant(body);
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
| **code** | `string` |  | [Defaults to `undefined`] |

### Return type

[**TenantDto**](TenantDto.md)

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

## internalListPlatformConfig

> Array&lt;PlatformConfigDto&gt; internalListPlatformConfig()

### Example

```ts
import {
  Configuration,
  BusinessSystemApiControllerApi,
} from '@wxcount/iam-client';
import type { InternalListPlatformConfigRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new BusinessSystemApiControllerApi();

  try {
    const data = await api.internalListPlatformConfig();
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

[**Array&lt;PlatformConfigDto&gt;**](PlatformConfigDto.md)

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

## internalListProvisioningRequests

> Array&lt;ProvisioningRequestDto&gt; internalListProvisioningRequests(tenantCode, status)

### Example

```ts
import {
  Configuration,
  BusinessSystemApiControllerApi,
} from '@wxcount/iam-client';
import type { InternalListProvisioningRequestsRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new BusinessSystemApiControllerApi();

  const body = {
    // string
    tenantCode: tenantCode_example,
    // string (optional)
    status: status_example,
  } satisfies InternalListProvisioningRequestsRequest;

  try {
    const data = await api.internalListProvisioningRequests(body);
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
| **tenantCode** | `string` |  | [Defaults to `undefined`] |
| **status** | `string` |  | [Optional] [Defaults to `undefined`] |

### Return type

[**Array&lt;ProvisioningRequestDto&gt;**](ProvisioningRequestDto.md)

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

## internalListTenants

> Array&lt;TenantDto&gt; internalListTenants(status)

### Example

```ts
import {
  Configuration,
  BusinessSystemApiControllerApi,
} from '@wxcount/iam-client';
import type { InternalListTenantsRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new BusinessSystemApiControllerApi();

  const body = {
    // string (optional)
    status: status_example,
  } satisfies InternalListTenantsRequest;

  try {
    const data = await api.internalListTenants(body);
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
| **status** | `string` |  | [Optional] [Defaults to `undefined`] |

### Return type

[**Array&lt;TenantDto&gt;**](TenantDto.md)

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

## internalReopenProvisioningForReconcile

> internalReopenProvisioningForReconcile(requestId)

### Example

```ts
import {
  Configuration,
  BusinessSystemApiControllerApi,
} from '@wxcount/iam-client';
import type { InternalReopenProvisioningForReconcileRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new BusinessSystemApiControllerApi();

  const body = {
    // number
    requestId: 789,
  } satisfies InternalReopenProvisioningForReconcileRequest;

  try {
    const data = await api.internalReopenProvisioningForReconcile(body);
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
| **requestId** | `number` |  | [Defaults to `undefined`] |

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

## internalReportBusinessStatus

> internalReportBusinessStatus(requestId, businessStatusRequest)

### Example

```ts
import {
  Configuration,
  BusinessSystemApiControllerApi,
} from '@wxcount/iam-client';
import type { InternalReportBusinessStatusRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new BusinessSystemApiControllerApi();

  const body = {
    // number
    requestId: 789,
    // BusinessStatusRequest
    businessStatusRequest: ...,
  } satisfies InternalReportBusinessStatusRequest;

  try {
    const data = await api.internalReportBusinessStatus(body);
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
| **requestId** | `number` |  | [Defaults to `undefined`] |
| **businessStatusRequest** | [BusinessStatusRequest](BusinessStatusRequest.md) |  | |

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
| **204** | No Content |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)

## internalRetryBusinessProvisioning

> { [key: string]: any; } internalRetryBusinessProvisioning(requestId)

### Example

```ts
import {
  Configuration,
  BusinessSystemApiControllerApi,
} from '@wxcount/iam-client';
import type { InternalRetryBusinessProvisioningRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new BusinessSystemApiControllerApi();

  const body = {
    // number
    requestId: 789,
  } satisfies InternalRetryBusinessProvisioningRequest;

  try {
    const data = await api.internalRetryBusinessProvisioning(body);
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
| **requestId** | `number` |  | [Defaults to `undefined`] |

### Return type

**{ [key: string]: any; }**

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

## internalTriggerBusinessProvisioning

> { [key: string]: any; } internalTriggerBusinessProvisioning(requestId)

### Example

```ts
import {
  Configuration,
  BusinessSystemApiControllerApi,
} from '@wxcount/iam-client';
import type { InternalTriggerBusinessProvisioningRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new BusinessSystemApiControllerApi();

  const body = {
    // number
    requestId: 789,
  } satisfies InternalTriggerBusinessProvisioningRequest;

  try {
    const data = await api.internalTriggerBusinessProvisioning(body);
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
| **requestId** | `number` |  | [Defaults to `undefined`] |

### Return type

**{ [key: string]: any; }**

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
