# KbRootBootstrapGrantRequest

## Properties

Name | Type
------------ | -------------
`creatorUserId` | string
`kbRootCategoryId` | string
`tenantCode` | string

## Example

```typescript
import type { KbRootBootstrapGrantRequest } from '@wxcount/iam-client'

// TODO: Update the object below with actual values
const example = {
  "creatorUserId": null,
  "kbRootCategoryId": null,
  "tenantCode": null,
} satisfies KbRootBootstrapGrantRequest

console.log(example)

// Convert the instance to a JSON string
const exampleJSON: string = JSON.stringify(example)
console.log(exampleJSON)

// Parse the JSON string back to an object
const exampleParsed = JSON.parse(exampleJSON) as KbRootBootstrapGrantRequest
console.log(exampleParsed)
```

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)
