# AclKbRootBootstrapControllerApi

All URIs are relative to *http://localhost:8080*

| Method | HTTP request | Description |
|------------- | ------------- | -------------|
| [**aclKbRootBootstrapGrantManager**](AclKbRootBootstrapControllerApi.md#aclkbrootbootstrapgrantmanager) | **POST** /api/acl/kb-root-bootstrap/grant-manager |  |
| [**aclKbRootBootstrapPrimaryTeam**](AclKbRootBootstrapControllerApi.md#aclkbrootbootstrapprimaryteam) | **GET** /api/acl/kb-root-bootstrap/primary-team |  |

## aclKbRootBootstrapGrantManager

> aclKbRootBootstrapGrantManager(kbRootBootstrapGrantRequest)

### Example

```ts
import {
  Configuration,
  AclKbRootBootstrapControllerApi,
} from '@wxcount/iam-client';
import type { AclKbRootBootstrapGrantManagerRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new AclKbRootBootstrapControllerApi();

  const body = {
    // KbRootBootstrapGrantRequest
    kbRootBootstrapGrantRequest: ...,
  } satisfies AclKbRootBootstrapGrantManagerRequest;

  try {
    const data = await api.aclKbRootBootstrapGrantManager(body);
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
| **kbRootBootstrapGrantRequest** | [KbRootBootstrapGrantRequest](KbRootBootstrapGrantRequest.md) |  | |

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
| **200** | OK |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)

## aclKbRootBootstrapPrimaryTeam

> KbRootBootstrapPrimaryTeamResponse aclKbRootBootstrapPrimaryTeam(userId)

### Example

```ts
import {
  Configuration,
  AclKbRootBootstrapControllerApi,
} from '@wxcount/iam-client';
import type { AclKbRootBootstrapPrimaryTeamRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new AclKbRootBootstrapControllerApi();

  const body = {
    // string
    userId: userId_example,
  } satisfies AclKbRootBootstrapPrimaryTeamRequest;

  try {
    const data = await api.aclKbRootBootstrapPrimaryTeam(body);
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
| **userId** | `string` |  | [Defaults to `undefined`] |

### Return type

[**KbRootBootstrapPrimaryTeamResponse**](KbRootBootstrapPrimaryTeamResponse.md)

### Authorization

No authorization required

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `*/*`

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | OK |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)
