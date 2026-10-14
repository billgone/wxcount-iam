/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface BindTotpResponse {

    recoveryCodes?: Array<string>;
}

export function instanceOfBindTotpResponse(value: object): value is BindTotpResponse {
    const v = value as Record<string, unknown>;
    return true;
}

export function BindTotpResponseFromJSON(json: any): BindTotpResponse {
    return BindTotpResponseFromJSONTyped(json, false);
}

export function BindTotpResponseFromJSONTyped(json: any, ignoreDiscriminator: boolean): BindTotpResponse {
    if (json == null) {
        return json;
    }
    return {

        'recoveryCodes': json['recoveryCodes'] == null ? undefined : json['recoveryCodes'],
    };
}

export function BindTotpResponseToJSON(json: any): BindTotpResponse {
    return BindTotpResponseToJSONTyped(json, false);
}

export function BindTotpResponseToJSONTyped(value?: BindTotpResponse | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'recoveryCodes': value['recoveryCodes'],
    };
}
