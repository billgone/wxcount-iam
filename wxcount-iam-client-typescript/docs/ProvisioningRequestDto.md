# ProvisioningRequestDto

## Properties

Name | Type
------------ | -------------
`currentStep` | number
`requestId` | number
`requestType` | string
`status` | string
`tenantCode` | string
`updatedAt` | Date

## Example

```typescript
import type { ProvisioningRequestDto } from '@wxcount/iam-client'

// TODO: Update the object below with actual values
const example = {
  "currentStep": null,
  "requestId": null,
  "requestType": null,
  "status": null,
  "tenantCode": null,
  "updatedAt": null,
} satisfies ProvisioningRequestDto

console.log(example)

// Convert the instance to a JSON string
const exampleJSON: string = JSON.stringify(example)
console.log(exampleJSON)

// Parse the JSON string back to an object
const exampleParsed = JSON.parse(exampleJSON) as ProvisioningRequestDto
console.log(exampleParsed)
```

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)
