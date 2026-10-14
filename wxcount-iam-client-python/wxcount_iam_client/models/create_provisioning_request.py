  # noqa: E501

from __future__ import annotations
import pprint
import re  # noqa: F401
import json

from pydantic import BaseModel, ConfigDict, Field, StrictInt, StrictStr, field_validator
from typing import Any, ClassVar, Dict, List, Optional
from typing_extensions import Annotated
from wxcount_iam_client.models.json_node import JsonNode
from typing import Optional, Set
from typing_extensions import Self
from pydantic_core import to_jsonable_python

class CreateProvisioningRequest(BaseModel):
     # noqa: E501
    payload: Optional[JsonNode] = None
    request_type: StrictStr = Field(alias="requestType")
    requested_by_admin_id: StrictInt = Field(alias="requestedByAdminId")
    tenant_code: Annotated[str, Field(min_length=1, strict=True)] = Field(alias="tenantCode")
    tenant_name: Annotated[str, Field(min_length=1, strict=True)] = Field(alias="tenantName")
    __properties: ClassVar[List[str]] = ["payload", "requestType", "requestedByAdminId", "tenantCode", "tenantName"]

    @field_validator('request_type')
    def request_type_validate_enum(cls, value):

        if value not in set(['create_tenant', 'resize_storage', 'change_plan', 'purge_data', 'toggle_status']):
            raise ValueError("must be one of enum values ('create_tenant', 'resize_storage', 'change_plan', 'purge_data', 'toggle_status')")
        return value

    @field_validator('tenant_code')
    def tenant_code_validate_regular_expression(cls, value):

        if not isinstance(value, str):
            value = str(value)

        if not re.match(r"^[a-z][a-z0-9_]{0,63}$", value):
            raise ValueError(r"must validate the regular expression /^[a-z][a-z0-9_]{0,63}$/")
        return value

    model_config = ConfigDict(
        validate_by_name=True,
        validate_by_alias=True,
        validate_assignment=True,
        protected_namespaces=(),
    )

    def to_str(self) -> str:

        return pprint.pformat(self.model_dump(by_alias=True))

    def to_json(self) -> str:

        return json.dumps(to_jsonable_python(self.to_dict()))

    @classmethod
    def from_json(cls, json_str: str) -> Optional[Self]:

        return cls.from_dict(json.loads(json_str))

    def to_dict(self) -> Dict[str, Any]:

        excluded_fields: Set[str] = set([
        ])

        _dict = self.model_dump(
            by_alias=True,
            exclude=excluded_fields,
            exclude_none=True,
        )

        if self.payload:
            _dict['payload'] = self.payload.to_dict()
        return _dict

    @classmethod
    def from_dict(cls, obj: Optional[Dict[str, Any]]) -> Optional[Self]:

        if obj is None:
            return None

        if not isinstance(obj, dict):
            return cls.model_validate(obj)

        _obj = cls.model_validate({
            "payload": JsonNode.from_dict(obj["payload"]) if obj.get("payload") is not None else None,
            "requestType": obj.get("requestType"),
            "requestedByAdminId": obj.get("requestedByAdminId"),
            "tenantCode": obj.get("tenantCode"),
            "tenantName": obj.get("tenantName")
        })
        return _obj
