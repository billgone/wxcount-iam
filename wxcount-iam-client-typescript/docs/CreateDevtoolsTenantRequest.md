# CreateDevtoolsTenantRequest

## Properties

Name | Type
------------ | -------------
`brandConfig` | [JsonNode](JsonNode.md)
`tenantCode` | string
`tenantName` | string

## Example

```typescript
import type { CreateDevtoolsTenantRequest } from '@wxcount/iam-client'

// TODO: Update the object below with actual values
const example = {
  "brandConfig": null,
  "tenantCode": null,
  "tenantName": null,
} satisfies CreateDevtoolsTenantRequest

console.log(example)

// Convert the instance to a JSON string
const exampleJSON: string = JSON.stringify(example)
console.log(exampleJSON)

// Parse the JSON string back to an object
const exampleParsed = JSON.parse(exampleJSON) as CreateDevtoolsTenantRequest
console.log(exampleParsed)
```

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)
