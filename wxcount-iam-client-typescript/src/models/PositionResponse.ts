/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface PositionResponse {

    code?: string;

    description?: string;

    id?: string;

    name?: string;
}

export function instanceOfPositionResponse(value: object): value is PositionResponse {
    const v = value as Record<string, unknown>;
    return true;
}

export function PositionResponseFromJSON(json: any): PositionResponse {
    return PositionResponseFromJSONTyped(json, false);
}

export function PositionResponseFromJSONTyped(json: any, ignoreDiscriminator: boolean): PositionResponse {
    if (json == null) {
        return json;
    }
    return {

        'code': json['code'] == null ? undefined : json['code'],
        'description': json['description'] == null ? undefined : json['description'],
        'id': json['id'] == null ? undefined : json['id'],
        'name': json['name'] == null ? undefined : json['name'],
    };
}

export function PositionResponseToJSON(json: any): PositionResponse {
    return PositionResponseToJSONTyped(json, false);
}

export function PositionResponseToJSONTyped(value?: PositionResponse | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'code': value['code'],
        'description': value['description'],
        'id': value['id'],
        'name': value['name'],
    };
}
