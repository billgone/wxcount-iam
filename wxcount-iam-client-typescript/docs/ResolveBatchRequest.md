# ResolveBatchRequest

## Properties

Name | Type
------------ | -------------
`checks` | [Array&lt;ResolveCheck&gt;](ResolveCheck.md)
`subjectUserId` | string
`tenantCode` | string

## Example

```typescript
import type { ResolveBatchRequest } from '@wxcount/iam-client'

// TODO: Update the object below with actual values
const example = {
  "checks": null,
  "subjectUserId": null,
  "tenantCode": null,
} satisfies ResolveBatchRequest

console.log(example)

// Convert the instance to a JSON string
const exampleJSON: string = JSON.stringify(example)
console.log(exampleJSON)

// Parse the JSON string back to an object
const exampleParsed = JSON.parse(exampleJSON) as ResolveBatchRequest
console.log(exampleParsed)
```

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)
