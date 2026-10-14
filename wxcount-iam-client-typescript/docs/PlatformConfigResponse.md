# PlatformConfigResponse

## Properties

Name | Type
------------ | -------------
`configKey` | string
`configValue` | [JsonNode](JsonNode.md)
`description` | string
`id` | number
`updatedAt` | string

## Example

```typescript
import type { PlatformConfigResponse } from '@wxcount/iam-client'

// TODO: Update the object below with actual values
const example = {
  "configKey": null,
  "configValue": null,
  "description": null,
  "id": null,
  "updatedAt": null,
} satisfies PlatformConfigResponse

console.log(example)

// Convert the instance to a JSON string
const exampleJSON: string = JSON.stringify(example)
console.log(exampleJSON)

// Parse the JSON string back to an object
const exampleParsed = JSON.parse(exampleJSON) as PlatformConfigResponse
console.log(exampleParsed)
```

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)
