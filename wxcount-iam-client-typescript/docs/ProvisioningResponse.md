# ProvisioningResponse

## Properties

Name | Type
------------ | -------------
`currentStep` | number
`errorMessage` | string
`id` | number
`payload` | [JsonNode](JsonNode.md)
`processedAt` | Date
`processedByAdminId` | number
`requestType` | string
`requestedByAdminId` | number
`status` | string
`tenantCode` | string
`tenantName` | string
`totalSteps` | number

## Example

```typescript
import type { ProvisioningResponse } from '@wxcount/iam-client'

// TODO: Update the object below with actual values
const example = {
  "currentStep": null,
  "errorMessage": null,
  "id": null,
  "payload": null,
  "processedAt": null,
  "processedByAdminId": null,
  "requestType": null,
  "requestedByAdminId": null,
  "status": null,
  "tenantCode": null,
  "tenantName": null,
  "totalSteps": null,
} satisfies ProvisioningResponse

console.log(example)

// Convert the instance to a JSON string
const exampleJSON: string = JSON.stringify(example)
console.log(exampleJSON)

// Parse the JSON string back to an object
const exampleParsed = JSON.parse(exampleJSON) as ProvisioningResponse
console.log(exampleParsed)
```

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)
