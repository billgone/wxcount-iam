# TenantDto

## Properties

Name | Type
------------ | -------------
`billingPlan` | string
`brandConfig` | [JsonNode](JsonNode.md)
`code` | string
`name` | string
`status` | string

## Example

```typescript
import type { TenantDto } from '@wxcount/iam-client'

// TODO: Update the object below with actual values
const example = {
  "billingPlan": null,
  "brandConfig": null,
  "code": null,
  "name": null,
  "status": null,
} satisfies TenantDto

console.log(example)

// Convert the instance to a JSON string
const exampleJSON: string = JSON.stringify(example)
console.log(exampleJSON)

// Parse the JSON string back to an object
const exampleParsed = JSON.parse(exampleJSON) as TenantDto
console.log(exampleParsed)
```

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)
