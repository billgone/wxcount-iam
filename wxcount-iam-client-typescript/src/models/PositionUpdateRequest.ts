/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface PositionUpdateRequest {

    code: string;

    description?: string;

    name: string;
}

export function instanceOfPositionUpdateRequest(value: object): value is PositionUpdateRequest {
    const v = value as Record<string, unknown>;
    if (!('code' in value) || v['code'] === undefined) return false;
    if (!('name' in value) || v['name'] === undefined) return false;
    return true;
}

export function PositionUpdateRequestFromJSON(json: any): PositionUpdateRequest {
    return PositionUpdateRequestFromJSONTyped(json, false);
}

export function PositionUpdateRequestFromJSONTyped(json: any, ignoreDiscriminator: boolean): PositionUpdateRequest {
    if (json == null) {
        return json;
    }
    return {

        'code': json['code'],
        'description': json['description'] == null ? undefined : json['description'],
        'name': json['name'],
    };
}

export function PositionUpdateRequestToJSON(json: any): PositionUpdateRequest {
    return PositionUpdateRequestToJSONTyped(json, false);
}

export function PositionUpdateRequestToJSONTyped(value?: PositionUpdateRequest | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'code': value['code'],
        'description': value['description'],
        'name': value['name'],
    };
}
