/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface AdminResponse {

    email?: string;

    id?: number;

    lastLoginAt?: Date;

    mfaEnabled?: boolean;

    role?: string;

    status?: string;

    username?: string;
}

export function instanceOfAdminResponse(value: object): value is AdminResponse {
    const v = value as Record<string, unknown>;
    return true;
}

export function AdminResponseFromJSON(json: any): AdminResponse {
    return AdminResponseFromJSONTyped(json, false);
}

export function AdminResponseFromJSONTyped(json: any, ignoreDiscriminator: boolean): AdminResponse {
    if (json == null) {
        return json;
    }
    return {

        'email': json['email'] == null ? undefined : json['email'],
        'id': json['id'] == null ? undefined : json['id'],
        'lastLoginAt': json['lastLoginAt'] == null ? undefined : (new Date(json['lastLoginAt'])),
        'mfaEnabled': json['mfaEnabled'] == null ? undefined : json['mfaEnabled'],
        'role': json['role'] == null ? undefined : json['role'],
        'status': json['status'] == null ? undefined : json['status'],
        'username': json['username'] == null ? undefined : json['username'],
    };
}

export function AdminResponseToJSON(json: any): AdminResponse {
    return AdminResponseToJSONTyped(json, false);
}

export function AdminResponseToJSONTyped(value?: AdminResponse | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'email': value['email'],
        'id': value['id'],
        'lastLoginAt': value['lastLoginAt'] == null ? value['lastLoginAt'] : value['lastLoginAt'].toISOString(),
        'mfaEnabled': value['mfaEnabled'],
        'role': value['role'],
        'status': value['status'],
        'username': value['username'],
    };
}
