/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface ChangePasswordRequest {

    currentPassword: string;

    newPassword: string;
}

export function instanceOfChangePasswordRequest(value: object): value is ChangePasswordRequest {
    const v = value as Record<string, unknown>;
    if (!('currentPassword' in value) || v['currentPassword'] === undefined) return false;
    if (!('newPassword' in value) || v['newPassword'] === undefined) return false;
    return true;
}

export function ChangePasswordRequestFromJSON(json: any): ChangePasswordRequest {
    return ChangePasswordRequestFromJSONTyped(json, false);
}

export function ChangePasswordRequestFromJSONTyped(json: any, ignoreDiscriminator: boolean): ChangePasswordRequest {
    if (json == null) {
        return json;
    }
    return {

        'currentPassword': json['currentPassword'],
        'newPassword': json['newPassword'],
    };
}

export function ChangePasswordRequestToJSON(json: any): ChangePasswordRequest {
    return ChangePasswordRequestToJSONTyped(json, false);
}

export function ChangePasswordRequestToJSONTyped(value?: ChangePasswordRequest | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'currentPassword': value['currentPassword'],
        'newPassword': value['newPassword'],
    };
}
