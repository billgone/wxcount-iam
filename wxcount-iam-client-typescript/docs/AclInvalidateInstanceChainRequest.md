# AclInvalidateInstanceChainRequest

## Properties

Name | Type
------------ | -------------
`newAncestorIds` | Set&lt;string&gt;
`oldAncestorIds` | Set&lt;string&gt;
`resourceType` | string
`tenantCode` | string

## Example

```typescript
import type { AclInvalidateInstanceChainRequest } from '@wxcount/iam-client'

// TODO: Update the object below with actual values
const example = {
  "newAncestorIds": null,
  "oldAncestorIds": null,
  "resourceType": null,
  "tenantCode": null,
} satisfies AclInvalidateInstanceChainRequest

console.log(example)

// Convert the instance to a JSON string
const exampleJSON: string = JSON.stringify(example)
console.log(exampleJSON)

// Parse the JSON string back to an object
const exampleParsed = JSON.parse(exampleJSON) as AclInvalidateInstanceChainRequest
console.log(exampleParsed)
```

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)
