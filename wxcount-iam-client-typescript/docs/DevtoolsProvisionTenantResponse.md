# DevtoolsProvisionTenantResponse

## Properties

Name | Type
------------ | -------------
`quotaDefaults` | { [key: string]: string; }
`requestId` | number
`tenantCode` | string

## Example

```typescript
import type { DevtoolsProvisionTenantResponse } from '@wxcount/iam-client'

// TODO: Update the object below with actual values
const example = {
  "quotaDefaults": null,
  "requestId": null,
  "tenantCode": null,
} satisfies DevtoolsProvisionTenantResponse

console.log(example)

// Convert the instance to a JSON string
const exampleJSON: string = JSON.stringify(example)
console.log(exampleJSON)

// Parse the JSON string back to an object
const exampleParsed = JSON.parse(exampleJSON) as DevtoolsProvisionTenantResponse
console.log(exampleParsed)
```

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)
