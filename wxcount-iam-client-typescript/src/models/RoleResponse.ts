/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface RoleResponse {

    code?: string;

    description?: string;

    id?: string;

    isBuiltin?: boolean;

    isSuper?: boolean;

    name?: string;

    ownerTeamId?: string;

    permissionCodes?: Set<string>;
}

export function instanceOfRoleResponse(value: object): value is RoleResponse {
    const v = value as Record<string, unknown>;
    return true;
}

export function RoleResponseFromJSON(json: any): RoleResponse {
    return RoleResponseFromJSONTyped(json, false);
}

export function RoleResponseFromJSONTyped(json: any, ignoreDiscriminator: boolean): RoleResponse {
    if (json == null) {
        return json;
    }
    return {

        'code': json['code'] == null ? undefined : json['code'],
        'description': json['description'] == null ? undefined : json['description'],
        'id': json['id'] == null ? undefined : json['id'],
        'isBuiltin': json['isBuiltin'] == null ? undefined : json['isBuiltin'],
        'isSuper': json['isSuper'] == null ? undefined : json['isSuper'],
        'name': json['name'] == null ? undefined : json['name'],
        'ownerTeamId': json['ownerTeamId'] == null ? undefined : json['ownerTeamId'],
        'permissionCodes': json['permissionCodes'] == null ? undefined : new Set(json['permissionCodes']),
    };
}

export function RoleResponseToJSON(json: any): RoleResponse {
    return RoleResponseToJSONTyped(json, false);
}

export function RoleResponseToJSONTyped(value?: RoleResponse | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'code': value['code'],
        'description': value['description'],
        'id': value['id'],
        'isBuiltin': value['isBuiltin'],
        'isSuper': value['isSuper'],
        'name': value['name'],
        'ownerTeamId': value['ownerTeamId'],
        'permissionCodes': value['permissionCodes'] == null ? undefined : Array.from(value['permissionCodes'] as Set<any>),
    };
}
