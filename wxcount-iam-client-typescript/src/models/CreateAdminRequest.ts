/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface CreateAdminRequest {

    email: string;

    password: string;

    role: string;

    username: string;
}

export function instanceOfCreateAdminRequest(value: object): value is CreateAdminRequest {
    const v = value as Record<string, unknown>;
    if (!('email' in value) || v['email'] === undefined) return false;
    if (!('password' in value) || v['password'] === undefined) return false;
    if (!('role' in value) || v['role'] === undefined) return false;
    if (!('username' in value) || v['username'] === undefined) return false;
    return true;
}

export function CreateAdminRequestFromJSON(json: any): CreateAdminRequest {
    return CreateAdminRequestFromJSONTyped(json, false);
}

export function CreateAdminRequestFromJSONTyped(json: any, ignoreDiscriminator: boolean): CreateAdminRequest {
    if (json == null) {
        return json;
    }
    return {

        'email': json['email'],
        'password': json['password'],
        'role': json['role'],
        'username': json['username'],
    };
}

export function CreateAdminRequestToJSON(json: any): CreateAdminRequest {
    return CreateAdminRequestToJSONTyped(json, false);
}

export function CreateAdminRequestToJSONTyped(value?: CreateAdminRequest | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'email': value['email'],
        'password': value['password'],
        'role': value['role'],
        'username': value['username'],
    };
}
