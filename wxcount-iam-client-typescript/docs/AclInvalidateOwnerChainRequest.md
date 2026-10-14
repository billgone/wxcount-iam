# AclInvalidateOwnerChainRequest

## Properties

Name | Type
------------ | -------------
`newEffectiveTeamId` | string
`oldEffectiveTeamId` | string
`resourceId` | string
`resourceType` | string
`tenantCode` | string

## Example

```typescript
import type { AclInvalidateOwnerChainRequest } from '@wxcount/iam-client'

// TODO: Update the object below with actual values
const example = {
  "newEffectiveTeamId": null,
  "oldEffectiveTeamId": null,
  "resourceId": null,
  "resourceType": null,
  "tenantCode": null,
} satisfies AclInvalidateOwnerChainRequest

console.log(example)

// Convert the instance to a JSON string
const exampleJSON: string = JSON.stringify(example)
console.log(exampleJSON)

// Parse the JSON string back to an object
const exampleParsed = JSON.parse(exampleJSON) as AclInvalidateOwnerChainRequest
console.log(exampleParsed)
```

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)
