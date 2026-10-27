# DevtoolsIdentityProvisionControllerApi

All URIs are relative to *http://localhost:8080*

| Method | HTTP request | Description |
|------------- | ------------- | -------------|
| [**provisionTenant**](DevtoolsIdentityProvisionControllerApi.md#provisiontenant) | **POST** /devtools/provisioning/tenant |  |
| [**seedTenant**](DevtoolsIdentityProvisionControllerApi.md#seedtenant) | **POST** /devtools/provisioning/seed-tenant |  |

## provisionTenant

> DevtoolsProvisionTenantResponse provisionTenant(createDevtoolsTenantRequest)

### Example

```ts
import {
  Configuration,
  DevtoolsIdentityProvisionControllerApi,
} from '@wxcount/iam-client';
import type { ProvisionTenantRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new DevtoolsIdentityProvisionControllerApi();

  const body = {
    // CreateDevtoolsTenantRequest
    createDevtoolsTenantRequest: ...,
  } satisfies ProvisionTenantRequest;

  try {
    const data = await api.provisionTenant(body);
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
| **createDevtoolsTenantRequest** | [CreateDevtoolsTenantRequest](CreateDevtoolsTenantRequest.md) |  | |

### Return type

[**DevtoolsProvisionTenantResponse**](DevtoolsProvisionTenantResponse.md)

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

## seedTenant

> DevtoolsSeedTenantResponse seedTenant(createDevtoolsTenantRequest)

### Example

```ts
import {
  Configuration,
  DevtoolsIdentityProvisionControllerApi,
} from '@wxcount/iam-client';
import type { SeedTenantRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new DevtoolsIdentityProvisionControllerApi();

  const body = {
    // CreateDevtoolsTenantRequest
    createDevtoolsTenantRequest: ...,
  } satisfies SeedTenantRequest;

  try {
    const data = await api.seedTenant(body);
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
| **createDevtoolsTenantRequest** | [CreateDevtoolsTenantRequest](CreateDevtoolsTenantRequest.md) |  | |

### Return type

[**DevtoolsSeedTenantResponse**](DevtoolsSeedTenantResponse.md)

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
