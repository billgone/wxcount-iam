/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface ErrorResponse {

    args?: Array<any>;

    code?: string;

    message?: string;

    messageKey?: string;
}

export function instanceOfErrorResponse(value: object): value is ErrorResponse {
    const v = value as Record<string, unknown>;
    return true;
}

export function ErrorResponseFromJSON(json: any): ErrorResponse {
    return ErrorResponseFromJSONTyped(json, false);
}

export function ErrorResponseFromJSONTyped(json: any, ignoreDiscriminator: boolean): ErrorResponse {
    if (json == null) {
        return json;
    }
    return {

        'args': json['args'] == null ? undefined : json['args'],
        'code': json['code'] == null ? undefined : json['code'],
        'message': json['message'] == null ? undefined : json['message'],
        'messageKey': json['messageKey'] == null ? undefined : json['messageKey'],
    };
}

export function ErrorResponseToJSON(json: any): ErrorResponse {
    return ErrorResponseToJSONTyped(json, false);
}

export function ErrorResponseToJSONTyped(value?: ErrorResponse | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'args': value['args'],
        'code': value['code'],
        'message': value['message'],
        'messageKey': value['messageKey'],
    };
}
