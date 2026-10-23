# PlatformConfigDto

## Properties

Name | Type
------------ | -------------
`description` | string
`key` | string
`value` | [JsonNode](JsonNode.md)

## Example

```typescript
import type { PlatformConfigDto } from '@wxcount/iam-client'

// TODO: Update the object below with actual values
const example = {
  "description": null,
  "key": null,
  "value": null,
} satisfies PlatformConfigDto

console.log(example)

// Convert the instance to a JSON string
const exampleJSON: string = JSON.stringify(example)
console.log(exampleJSON)

// Parse the JSON string back to an object
const exampleParsed = JSON.parse(exampleJSON) as PlatformConfigDto
console.log(exampleParsed)
```

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)
