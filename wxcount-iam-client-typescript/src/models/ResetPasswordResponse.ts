/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface ResetPasswordResponse {

    tempPassword?: string;
}

export function instanceOfResetPasswordResponse(value: object): value is ResetPasswordResponse {
    const v = value as Record<string, unknown>;
    return true;
}

export function ResetPasswordResponseFromJSON(json: any): ResetPasswordResponse {
    return ResetPasswordResponseFromJSONTyped(json, false);
}

export function ResetPasswordResponseFromJSONTyped(json: any, ignoreDiscriminator: boolean): ResetPasswordResponse {
    if (json == null) {
        return json;
    }
    return {

        'tempPassword': json['tempPassword'] == null ? undefined : json['tempPassword'],
    };
}

export function ResetPasswordResponseToJSON(json: any): ResetPasswordResponse {
    return ResetPasswordResponseToJSONTyped(json, false);
}

export function ResetPasswordResponseToJSONTyped(value?: ResetPasswordResponse | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'tempPassword': value['tempPassword'],
    };
}
