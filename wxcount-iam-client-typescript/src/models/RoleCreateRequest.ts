/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface RoleCreateRequest {

    code: string;

    description?: string;

    isSuper?: boolean;

    name: string;

    ownerTeamId: string;

    permissionCodes?: Set<string>;
}

export function instanceOfRoleCreateRequest(value: object): value is RoleCreateRequest {
    const v = value as Record<string, unknown>;
    if (!('code' in value) || v['code'] === undefined) return false;
    if (!('name' in value) || v['name'] === undefined) return false;
    if (!('ownerTeamId' in value) || v['ownerTeamId'] === undefined) return false;
    return true;
}

export function RoleCreateRequestFromJSON(json: any): RoleCreateRequest {
    return RoleCreateRequestFromJSONTyped(json, false);
}

export function RoleCreateRequestFromJSONTyped(json: any, ignoreDiscriminator: boolean): RoleCreateRequest {
    if (json == null) {
        return json;
    }
    return {

        'code': json['code'],
        'description': json['description'] == null ? undefined : json['description'],
        'isSuper': json['isSuper'] == null ? undefined : json['isSuper'],
        'name': json['name'],
        'ownerTeamId': json['ownerTeamId'],
        'permissionCodes': json['permissionCodes'] == null ? undefined : new Set(json['permissionCodes']),
    };
}

export function RoleCreateRequestToJSON(json: any): RoleCreateRequest {
    return RoleCreateRequestToJSONTyped(json, false);
}

export function RoleCreateRequestToJSONTyped(value?: RoleCreateRequest | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'code': value['code'],
        'description': value['description'],
        'isSuper': value['isSuper'],
        'name': value['name'],
        'ownerTeamId': value['ownerTeamId'],
        'permissionCodes': value['permissionCodes'] == null ? undefined : Array.from(value['permissionCodes'] as Set<any>),
    };
}
