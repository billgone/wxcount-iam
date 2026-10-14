/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface PositionCreateRequest {

    code: string;

    description?: string;

    name: string;
}

export function instanceOfPositionCreateRequest(value: object): value is PositionCreateRequest {
    const v = value as Record<string, unknown>;
    if (!('code' in value) || v['code'] === undefined) return false;
    if (!('name' in value) || v['name'] === undefined) return false;
    return true;
}

export function PositionCreateRequestFromJSON(json: any): PositionCreateRequest {
    return PositionCreateRequestFromJSONTyped(json, false);
}

export function PositionCreateRequestFromJSONTyped(json: any, ignoreDiscriminator: boolean): PositionCreateRequest {
    if (json == null) {
        return json;
    }
    return {

        'code': json['code'],
        'description': json['description'] == null ? undefined : json['description'],
        'name': json['name'],
    };
}

export function PositionCreateRequestToJSON(json: any): PositionCreateRequest {
    return PositionCreateRequestToJSONTyped(json, false);
}

export function PositionCreateRequestToJSONTyped(value?: PositionCreateRequest | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'code': value['code'],
        'description': value['description'],
        'name': value['name'],
    };
}
