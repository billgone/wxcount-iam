/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';
import type { JsonNode } from './JsonNode';
import {
    JsonNodeFromJSON,
    JsonNodeFromJSONTyped,
    JsonNodeToJSON,
    JsonNodeToJSONTyped,
} from './JsonNode';

export interface PlatformConfigDto {

    description?: string;

    key?: string;

    value?: JsonNode;
}

export function instanceOfPlatformConfigDto(value: object): value is PlatformConfigDto {
    const v = value as Record<string, unknown>;
    return true;
}

export function PlatformConfigDtoFromJSON(json: any): PlatformConfigDto {
    return PlatformConfigDtoFromJSONTyped(json, false);
}

export function PlatformConfigDtoFromJSONTyped(json: any, ignoreDiscriminator: boolean): PlatformConfigDto {
    if (json == null) {
        return json;
    }
    return {

        'description': json['description'] == null ? undefined : json['description'],
        'key': json['key'] == null ? undefined : json['key'],
        'value': json['value'] == null ? undefined : JsonNodeFromJSON(json['value']),
    };
}

export function PlatformConfigDtoToJSON(json: any): PlatformConfigDto {
    return PlatformConfigDtoToJSONTyped(json, false);
}

export function PlatformConfigDtoToJSONTyped(value?: PlatformConfigDto | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'description': value['description'],
        'key': value['key'],
        'value': JsonNodeToJSON(value['value']),
    };
}
