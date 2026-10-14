/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface TeamUpdateRequest {

    code: string;

    name: string;
}

export function instanceOfTeamUpdateRequest(value: object): value is TeamUpdateRequest {
    const v = value as Record<string, unknown>;
    if (!('code' in value) || v['code'] === undefined) return false;
    if (!('name' in value) || v['name'] === undefined) return false;
    return true;
}

export function TeamUpdateRequestFromJSON(json: any): TeamUpdateRequest {
    return TeamUpdateRequestFromJSONTyped(json, false);
}

export function TeamUpdateRequestFromJSONTyped(json: any, ignoreDiscriminator: boolean): TeamUpdateRequest {
    if (json == null) {
        return json;
    }
    return {

        'code': json['code'],
        'name': json['name'],
    };
}

export function TeamUpdateRequestToJSON(json: any): TeamUpdateRequest {
    return TeamUpdateRequestToJSONTyped(json, false);
}

export function TeamUpdateRequestToJSONTyped(value?: TeamUpdateRequest | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'code': value['code'],
        'name': value['name'],
    };
}
