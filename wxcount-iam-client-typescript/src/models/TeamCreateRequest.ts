/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface TeamCreateRequest {

    code: string;

    name: string;

    parentId?: string;
}

export function instanceOfTeamCreateRequest(value: object): value is TeamCreateRequest {
    const v = value as Record<string, unknown>;
    if (!('code' in value) || v['code'] === undefined) return false;
    if (!('name' in value) || v['name'] === undefined) return false;
    return true;
}

export function TeamCreateRequestFromJSON(json: any): TeamCreateRequest {
    return TeamCreateRequestFromJSONTyped(json, false);
}

export function TeamCreateRequestFromJSONTyped(json: any, ignoreDiscriminator: boolean): TeamCreateRequest {
    if (json == null) {
        return json;
    }
    return {

        'code': json['code'],
        'name': json['name'],
        'parentId': json['parentId'] == null ? undefined : json['parentId'],
    };
}

export function TeamCreateRequestToJSON(json: any): TeamCreateRequest {
    return TeamCreateRequestToJSONTyped(json, false);
}

export function TeamCreateRequestToJSONTyped(value?: TeamCreateRequest | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'code': value['code'],
        'name': value['name'],
        'parentId': value['parentId'],
    };
}
