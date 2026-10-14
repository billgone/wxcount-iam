/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface RoleUpdatePermissionsRequest {

    permissionCodes?: Set<string>;
}

export function instanceOfRoleUpdatePermissionsRequest(value: object): value is RoleUpdatePermissionsRequest {
    const v = value as Record<string, unknown>;
    return true;
}

export function RoleUpdatePermissionsRequestFromJSON(json: any): RoleUpdatePermissionsRequest {
    return RoleUpdatePermissionsRequestFromJSONTyped(json, false);
}

export function RoleUpdatePermissionsRequestFromJSONTyped(json: any, ignoreDiscriminator: boolean): RoleUpdatePermissionsRequest {
    if (json == null) {
        return json;
    }
    return {

        'permissionCodes': json['permissionCodes'] == null ? undefined : new Set(json['permissionCodes']),
    };
}

export function RoleUpdatePermissionsRequestToJSON(json: any): RoleUpdatePermissionsRequest {
    return RoleUpdatePermissionsRequestToJSONTyped(json, false);
}

export function RoleUpdatePermissionsRequestToJSONTyped(value?: RoleUpdatePermissionsRequest | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'permissionCodes': value['permissionCodes'] == null ? undefined : Array.from(value['permissionCodes'] as Set<any>),
    };
}
