/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface ResetPasswordRequest {

    newPassword: string;
}

export function instanceOfResetPasswordRequest(value: object): value is ResetPasswordRequest {
    const v = value as Record<string, unknown>;
    if (!('newPassword' in value) || v['newPassword'] === undefined) return false;
    return true;
}

export function ResetPasswordRequestFromJSON(json: any): ResetPasswordRequest {
    return ResetPasswordRequestFromJSONTyped(json, false);
}

export function ResetPasswordRequestFromJSONTyped(json: any, ignoreDiscriminator: boolean): ResetPasswordRequest {
    if (json == null) {
        return json;
    }
    return {

        'newPassword': json['newPassword'],
    };
}

export function ResetPasswordRequestToJSON(json: any): ResetPasswordRequest {
    return ResetPasswordRequestToJSONTyped(json, false);
}

export function ResetPasswordRequestToJSONTyped(value?: ResetPasswordRequest | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'newPassword': value['newPassword'],
    };
}
