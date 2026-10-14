/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface TotpSetupResponse {

    otpAuthUri?: string;

    secret?: string;
}

export function instanceOfTotpSetupResponse(value: object): value is TotpSetupResponse {
    const v = value as Record<string, unknown>;
    return true;
}

export function TotpSetupResponseFromJSON(json: any): TotpSetupResponse {
    return TotpSetupResponseFromJSONTyped(json, false);
}

export function TotpSetupResponseFromJSONTyped(json: any, ignoreDiscriminator: boolean): TotpSetupResponse {
    if (json == null) {
        return json;
    }
    return {

        'otpAuthUri': json['otpAuthUri'] == null ? undefined : json['otpAuthUri'],
        'secret': json['secret'] == null ? undefined : json['secret'],
    };
}

export function TotpSetupResponseToJSON(json: any): TotpSetupResponse {
    return TotpSetupResponseToJSONTyped(json, false);
}

export function TotpSetupResponseToJSONTyped(value?: TotpSetupResponse | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'otpAuthUri': value['otpAuthUri'],
        'secret': value['secret'],
    };
}
