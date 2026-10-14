/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface PlatformConfigUpdateRequest {

    configValue: string;

    description?: string;
}

export function instanceOfPlatformConfigUpdateRequest(value: object): value is PlatformConfigUpdateRequest {
    const v = value as Record<string, unknown>;
    if (!('configValue' in value) || v['configValue'] === undefined) return false;
    return true;
}

export function PlatformConfigUpdateRequestFromJSON(json: any): PlatformConfigUpdateRequest {
    return PlatformConfigUpdateRequestFromJSONTyped(json, false);
}

export function PlatformConfigUpdateRequestFromJSONTyped(json: any, ignoreDiscriminator: boolean): PlatformConfigUpdateRequest {
    if (json == null) {
        return json;
    }
    return {

        'configValue': json['configValue'],
        'description': json['description'] == null ? undefined : json['description'],
    };
}

export function PlatformConfigUpdateRequestToJSON(json: any): PlatformConfigUpdateRequest {
    return PlatformConfigUpdateRequestToJSONTyped(json, false);
}

export function PlatformConfigUpdateRequestToJSONTyped(value?: PlatformConfigUpdateRequest | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'configValue': value['configValue'],
        'description': value['description'],
    };
}
