/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface RegisterResponse {

    email?: string;

    roles?: Array<string>;

    tenantCode?: string;

    userId?: string;

    username?: string;
}

export function instanceOfRegisterResponse(value: object): value is RegisterResponse {
    const v = value as Record<string, unknown>;
    return true;
}

export function RegisterResponseFromJSON(json: any): RegisterResponse {
    return RegisterResponseFromJSONTyped(json, false);
}

export function RegisterResponseFromJSONTyped(json: any, ignoreDiscriminator: boolean): RegisterResponse {
    if (json == null) {
        return json;
    }
    return {

        'email': json['email'] == null ? undefined : json['email'],
        'roles': json['roles'] == null ? undefined : json['roles'],
        'tenantCode': json['tenantCode'] == null ? undefined : json['tenantCode'],
        'userId': json['userId'] == null ? undefined : json['userId'],
        'username': json['username'] == null ? undefined : json['username'],
    };
}

export function RegisterResponseToJSON(json: any): RegisterResponse {
    return RegisterResponseToJSONTyped(json, false);
}

export function RegisterResponseToJSONTyped(value?: RegisterResponse | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'email': value['email'],
        'roles': value['roles'],
        'tenantCode': value['tenantCode'],
        'userId': value['userId'],
        'username': value['username'],
    };
}
